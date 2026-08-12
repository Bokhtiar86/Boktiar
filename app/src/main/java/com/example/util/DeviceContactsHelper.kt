package com.example.util

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.content.ContextCompat

data class DeviceContactItem(
    val name: String,
    val phoneNumber: String,
    var isSelected: Boolean = false
)

object DeviceContactsHelper {

    fun hasContactsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Fetch all contacts saved on the mobile device (SIM, Phone storage, Google Account).
     */
    fun fetchDeviceContacts(context: Context): List<DeviceContactItem> {
        if (!hasContactsPermission(context)) return emptyList()

        val contactsList = mutableListOf<DeviceContactItem>()
        val contentResolver = context.contentResolver
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI

        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.CONTACT_ID
        )

        try {
            contentResolver.query(
                uri,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                val seenNumbers = mutableSetOf<String>()

                while (cursor.moveToNext()) {
                    var name = if (nameIndex >= 0) cursor.getString(nameIndex) else null
                    if (name.isNullOrBlank()) {
                        name = "Saved Contact"
                    }

                    val number = if (numberIndex >= 0) cursor.getString(numberIndex) else ""
                    val cleanNumber = cleanPhoneNumber(number ?: "")

                    if (cleanNumber.isNotBlank() && !seenNumbers.contains(cleanNumber)) {
                        seenNumbers.add(cleanNumber)
                        contactsList.add(
                            DeviceContactItem(
                                name = name,
                                phoneNumber = cleanNumber
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return contactsList
    }

    /**
     * Extract contact details when user picks a contact from the System Phone Contact Picker.
     */
    fun getContactFromUri(context: Context, contactUri: Uri): DeviceContactItem? {
        val contentResolver = context.contentResolver
        var contactName = "Mobile Contact"
        var phoneNumber = ""

        try {
            // First try querying Phone CONTENT_URI directly
            contentResolver.query(contactUri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    if (nameIdx >= 0) {
                        val nameStr = cursor.getString(nameIdx)
                        if (!nameStr.isNullOrBlank()) contactName = nameStr
                    }

                    val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    if (numIdx >= 0) {
                        phoneNumber = cursor.getString(numIdx) ?: ""
                    }

                    val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                    val hasPhoneIdx = cursor.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)

                    val hasPhone = if (hasPhoneIdx >= 0) cursor.getInt(hasPhoneIdx) else 1
                    val contactId = if (idIdx >= 0) cursor.getString(idIdx) else null

                    if (phoneNumber.isBlank() && hasPhone > 0 && contactId != null) {
                        // Query Phone number by ID
                        contentResolver.query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                            arrayOf(contactId),
                            null
                        )?.use { phoneCursor ->
                            if (phoneCursor.moveToFirst()) {
                                val pIdx = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                                if (pIdx >= 0) phoneNumber = phoneCursor.getString(pIdx) ?: ""
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val cleanedNumber = cleanPhoneNumber(phoneNumber)
        return if (cleanedNumber.isNotBlank()) {
            DeviceContactItem(name = contactName, phoneNumber = cleanedNumber)
        } else null
    }

    private fun cleanPhoneNumber(rawNumber: String): String {
        val trimmed = rawNumber.trim()
        val hasPlus = trimmed.startsWith("+")
        val digitsOnly = trimmed.replace("[^0-9]".toRegex(), "")
        return if (hasPlus) "+$digitsOnly" else digitsOnly
    }
}
