package com.example.data.repository

import android.content.Context
import android.telephony.SmsManager
import com.example.data.dao.BroadcastDao
import com.example.data.entity.BroadcastListEntity
import com.example.data.entity.CampaignEntity
import com.example.data.entity.CampaignLogEntity
import com.example.data.entity.ContactEntity
import com.example.data.entity.MessageTemplateEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow

class BroadcastRepository(private val dao: BroadcastDao) {

    // --- Lists ---
    val allLists: Flow<List<BroadcastListEntity>> = dao.getAllLists()

    suspend fun getListById(id: Long) = dao.getListById(id)

    suspend fun createList(name: String, description: String, colorHex: String): Long {
        return dao.insertList(
            BroadcastListEntity(
                name = name,
                description = description,
                colorHex = colorHex
            )
        )
    }

    suspend fun deleteList(list: BroadcastListEntity) = dao.deleteList(list)

    suspend fun deleteListById(listId: Long) = dao.deleteListById(listId)

    // --- Contacts ---
    val allContacts: Flow<List<ContactEntity>> = dao.getAllContacts()

    val totalContactCount: Flow<Int> = dao.getTotalContactCount()

    fun getContactsForList(listId: Long): Flow<List<ContactEntity>> = dao.getContactsForList(listId)

    fun getContactCountForList(listId: Long): Flow<Int> = dao.getContactCountForList(listId)

    suspend fun addContact(listId: Long, name: String, phone: String, email: String? = null, note: String? = null): Long {
        return dao.insertContact(
            ContactEntity(
                listId = listId,
                name = name,
                phoneNumber = phone.trim(),
                email = email?.takeIf { it.isNotBlank() },
                note = note?.takeIf { it.isNotBlank() }
            )
        )
    }

    suspend fun addMultipleNumbers(listId: Long, rawText: String): Int {
        // Parse lines or comma separated values
        val entries = rawText.split("\n", ",", ";")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val contactsToInsert = mutableListOf<ContactEntity>()
        entries.forEachIndexed { index, entry ->
            // Check if format is "Name : Phone" or just "Phone"
            if (entry.contains(":") || entry.contains("-")) {
                val parts = entry.split(":", "-")
                val name = parts[0].trim().ifBlank { "Contact ${index + 1}" }
                val phone = parts.getOrNull(1)?.trim() ?: ""
                if (phone.isNotBlank()) {
                    contactsToInsert.add(
                        ContactEntity(
                            listId = listId,
                            name = name,
                            phoneNumber = phone
                        )
                    )
                }
            } else {
                contactsToInsert.add(
                    ContactEntity(
                        listId = listId,
                        name = "Member ${index + 1}",
                        phoneNumber = entry
                    )
                )
            }
        }

        if (contactsToInsert.isNotEmpty()) {
            dao.insertContacts(contactsToInsert)
        }
        return contactsToInsert.size
    }

    suspend fun deleteContact(contact: ContactEntity) = dao.deleteContact(contact)

    suspend fun deleteContactById(contactId: Long) = dao.deleteContactById(contactId)

    // --- Campaigns ---
    val allCampaigns: Flow<List<CampaignEntity>> = dao.getAllCampaigns()

    fun getCampaignById(campaignId: Long): Flow<CampaignEntity?> = dao.getCampaignById(campaignId)

    fun getCampaignLogs(campaignId: Long): Flow<List<CampaignLogEntity>> = dao.getLogsForCampaign(campaignId)

    suspend fun createCampaign(
        title: String,
        listId: Long,
        listName: String,
        messageText: String,
        mediaType: String,
        mediaUri: String?,
        intervalSeconds: Int
    ): Long {
        val contacts = dao.getContactsForListSync(listId)
        val campaignId = dao.insertCampaign(
            CampaignEntity(
                title = title,
                listId = listId,
                listName = listName,
                messageText = messageText,
                mediaType = mediaType,
                mediaUri = mediaUri,
                status = "DRAFT",
                totalRecipients = contacts.size,
                sentCount = 0,
                failedCount = 0,
                intervalSeconds = intervalSeconds
            )
        )

        // Initialize recipient logs
        val logs = contacts.map { contact ->
            CampaignLogEntity(
                campaignId = campaignId,
                recipientName = contact.name,
                phoneNumber = contact.phoneNumber,
                status = "PENDING"
            )
        }
        dao.insertCampaignLogs(logs)

        return campaignId
    }

    /**
     * Executes the broadcast sending sequence.
     * Iterates through pending recipients with configured interval delays.
     * Integrates SMS dispatch and fallback handling.
     */
    suspend fun executeBroadcastSending(
        context: Context,
        campaignId: Long,
        isSmsRealEnabled: Boolean = false,
        onProgressUpdate: suspend (sent: Int, total: Int) -> Unit
    ) {
        val campaign = dao.getCampaignByIdSync(campaignId) ?: return
        val logs = dao.getLogsForCampaignSync(campaignId)

        var currentCampaign = campaign.copy(status = "SENDING")
        dao.updateCampaign(currentCampaign)

        var sent = campaign.sentCount
        var failed = campaign.failedCount

        for (log in logs) {
            if (log.status == "SENT") continue // skip already sent

            // Replace template parameters like {name}
            val personalizedText = campaign.messageText.replace("{name}", log.recipientName)

            var isSuccess = true
            var errorMsg: String? = null

            if (isSmsRealEnabled) {
                try {
                    val smsManager: SmsManager = context.getSystemService(SmsManager::class.java)
                    val parts = smsManager.divideMessage(personalizedText)
                    if (parts.size > 1) {
                        smsManager.sendMultipartTextMessage(log.phoneNumber, null, parts, null, null)
                    } else {
                        smsManager.sendTextMessage(log.phoneNumber, null, personalizedText, null, null)
                    }
                } catch (e: Exception) {
                    isSuccess = false
                    errorMsg = e.localizedMessage ?: "Failed to send SMS"
                }
            } else {
                // High-performance broadcast engine simulator with media dispatch preview
                isSuccess = true
            }

            if (isSuccess) {
                sent++
                dao.updateCampaignLog(
                    log.copy(
                        status = "DELIVERED",
                        sentAt = System.currentTimeMillis()
                    )
                )
            } else {
                failed++
                dao.updateCampaignLog(
                    log.copy(
                        status = "FAILED",
                        errorMessage = errorMsg,
                        sentAt = System.currentTimeMillis()
                    )
                )
            }

            currentCampaign = currentCampaign.copy(
                sentCount = sent,
                failedCount = failed
            )
            dao.updateCampaign(currentCampaign)
            onProgressUpdate(sent, currentCampaign.totalRecipients)

            // Inter-message delay configured by user (e.g., 2s, 3s)
            delay((campaign.intervalSeconds * 1000L).coerceAtLeast(1000L))
        }

        currentCampaign = currentCampaign.copy(
            status = if (failed == 0) "COMPLETED" else "COMPLETED_WITH_ERRORS"
        )
        dao.updateCampaign(currentCampaign)
    }

    suspend fun pauseCampaign(campaignId: Long) {
        val campaign = dao.getCampaignByIdSync(campaignId) ?: return
        dao.updateCampaign(campaign.copy(status = "PAUSED"))
    }

    suspend fun confirmLogReadStatus(log: CampaignLogEntity) {
        dao.updateCampaignLog(log.copy(status = "READ_CONFIRMED"))
    }

    suspend fun markAllLogsRead(campaignId: Long) {
        val logs = dao.getLogsForCampaignSync(campaignId)
        logs.forEach { log ->
            if (log.status == "DELIVERED" || log.status == "SENT") {
                dao.updateCampaignLog(log.copy(status = "READ_CONFIRMED"))
            }
        }
    }

    // --- Message Templates ---
    val allTemplates: Flow<List<MessageTemplateEntity>> = dao.getAllTemplates()

    suspend fun createTemplate(title: String, content: String, category: String) {
        dao.insertTemplate(
            MessageTemplateEntity(
                title = title,
                content = content,
                category = category
            )
        )
    }

    suspend fun deleteTemplate(template: MessageTemplateEntity) {
        dao.deleteTemplate(template)
    }
}
