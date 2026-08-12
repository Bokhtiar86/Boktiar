package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.BroadcastListEntity
import com.example.data.entity.CampaignEntity
import com.example.data.entity.CampaignLogEntity
import com.example.data.entity.ContactEntity
import com.example.data.entity.MessageTemplateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BroadcastDao {

    // --- Broadcast Lists ---
    @Query("SELECT * FROM broadcast_lists ORDER BY createdAt DESC")
    fun getAllLists(): Flow<List<BroadcastListEntity>>

    @Query("SELECT * FROM broadcast_lists WHERE id = :listId")
    suspend fun getListById(listId: Long): BroadcastListEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: BroadcastListEntity): Long

    @Update
    suspend fun updateList(list: BroadcastListEntity)

    @Delete
    suspend fun deleteList(list: BroadcastListEntity)

    @Query("DELETE FROM broadcast_lists WHERE id = :listId")
    suspend fun deleteListById(listId: Long)

    // --- Contacts ---
    @Query("SELECT * FROM contacts ORDER BY name ASC")
    fun getAllContacts(): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE listId = :listId ORDER BY name ASC")
    fun getContactsForList(listId: Long): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE listId = :listId")
    suspend fun getContactsForListSync(listId: Long): List<ContactEntity>

    @Query("SELECT COUNT(*) FROM contacts WHERE listId = :listId")
    fun getContactCountForList(listId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM contacts")
    fun getTotalContactCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>)

    @Update
    suspend fun updateContact(contact: ContactEntity)

    @Delete
    suspend fun deleteContact(contact: ContactEntity)

    @Query("DELETE FROM contacts WHERE id = :contactId")
    suspend fun deleteContactById(contactId: Long)

    // --- Campaigns ---
    @Query("SELECT * FROM campaigns ORDER BY createdAt DESC")
    fun getAllCampaigns(): Flow<List<CampaignEntity>>

    @Query("SELECT * FROM campaigns WHERE id = :campaignId")
    fun getCampaignById(campaignId: Long): Flow<CampaignEntity?>

    @Query("SELECT * FROM campaigns WHERE id = :campaignId")
    suspend fun getCampaignByIdSync(campaignId: Long): CampaignEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: CampaignEntity): Long

    @Update
    suspend fun updateCampaign(campaign: CampaignEntity)

    @Delete
    suspend fun deleteCampaign(campaign: CampaignEntity)

    // --- Campaign Logs ---
    @Query("SELECT * FROM campaign_logs WHERE campaignId = :campaignId ORDER BY id ASC")
    fun getLogsForCampaign(campaignId: Long): Flow<List<CampaignLogEntity>>

    @Query("SELECT * FROM campaign_logs WHERE campaignId = :campaignId ORDER BY id ASC")
    suspend fun getLogsForCampaignSync(campaignId: Long): List<CampaignLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaignLog(log: CampaignLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaignLogs(logs: List<CampaignLogEntity>)

    @Update
    suspend fun updateCampaignLog(log: CampaignLogEntity)

    // --- Message Templates ---
    @Query("SELECT * FROM message_templates ORDER BY title ASC")
    fun getAllTemplates(): Flow<List<MessageTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplate(template: MessageTemplateEntity): Long

    @Delete
    suspend fun deleteTemplate(template: MessageTemplateEntity)
}
