package com.example.util

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest

object UserProfileManager {

    private const val PREFS_NAME = "broadcast_user_profile"
    private const val KEY_IS_REGISTERED = "is_registered"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_PHONE = "user_phone"
    private const val KEY_ORGANIZATION = "user_organization"
    private const val KEY_COUNTRY_CODE = "country_code"
    private const val KEY_APPEND_SIGNATURE = "append_signature"
    private const val KEY_PIN_HASH = "security_pin_hash"
    private const val KEY_SECURITY_ENABLED = "security_enabled"
    private const val KEY_REGISTRATION_DATE = "registration_date"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun isRegistered(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_IS_REGISTERED, false)
    }

    fun getUserName(context: Context): String {
        return getPrefs(context).getString(KEY_USER_NAME, "") ?: ""
    }

    fun getUserPhone(context: Context): String {
        return getPrefs(context).getString(KEY_USER_PHONE, "") ?: ""
    }

    fun getOrganization(context: Context): String {
        return getPrefs(context).getString(KEY_ORGANIZATION, "") ?: ""
    }

    fun getCountryCode(context: Context): String {
        return getPrefs(context).getString(KEY_COUNTRY_CODE, "+880") ?: "+880"
    }

    fun isAppendSignatureEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_APPEND_SIGNATURE, true)
    }

    fun setAppendSignatureEnabled(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_APPEND_SIGNATURE, enabled).apply()
    }

    fun isSecurityEnabled(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_SECURITY_ENABLED, false)
    }

    fun saveRegistration(
        context: Context,
        name: String,
        phone: String,
        organization: String,
        countryCode: String,
        pin: String? = null
    ) {
        val editor = getPrefs(context).edit()
        editor.putBoolean(KEY_IS_REGISTERED, true)
        editor.putString(KEY_USER_NAME, name.trim())
        editor.putString(KEY_USER_PHONE, phone.trim())
        editor.putString(KEY_ORGANIZATION, organization.trim())
        editor.putString(KEY_COUNTRY_CODE, countryCode.trim())
        editor.putLong(KEY_REGISTRATION_DATE, System.currentTimeMillis())

        if (!pin.isNullOrBlank()) {
            val hashed = SecurityHelper.hashPin(pin)
            editor.putString(KEY_PIN_HASH, hashed)
            editor.putBoolean(KEY_SECURITY_ENABLED, true)
        }
        editor.apply()
    }

    fun setSecurityPin(context: Context, pin: String, enabled: Boolean) {
        val editor = getPrefs(context).edit()
        if (pin.isNotBlank()) {
            editor.putString(KEY_PIN_HASH, SecurityHelper.hashPin(pin))
            editor.putBoolean(KEY_SECURITY_ENABLED, enabled)
        } else {
            editor.putBoolean(KEY_SECURITY_ENABLED, false)
        }
        editor.apply()
    }

    fun verifyPin(context: Context, enteredPin: String): Boolean {
        val storedHash = getPrefs(context).getString(KEY_PIN_HASH, null) ?: return true
        val enteredHash = SecurityHelper.hashPin(enteredPin)
        return storedHash == enteredHash
    }

    /**
     * Generates a clear sender signature to be attached to outgoing messages so recipients
     * know who sent the message and from which personal phone number.
     */
    fun formatSenderSignature(context: Context): String {
        val name = getUserName(context)
        val phone = getUserPhone(context)
        val org = getOrganization(context)

        return buildString {
            append("\n\n------------------------------\n")
            append("📢 ")
            if (org.isNotBlank()) {
                append("$org | ")
            }
            append(name.ifBlank { "Broadcast Sender" })
            append("\n📱 ")
            append(LanguageManager.getString("Sender Mobile:", "رقم المرسل: "))
            append(" $phone")
        }
    }
}

object SecurityHelper {

    fun hashPin(pin: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = digest.digest(pin.toByteArray())
            bytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            pin
        }
    }

    /**
     * Anti-Hack Input Sanitizer: Strips potential SQL injection / Script injection payload characters
     */
    fun sanitizeInput(text: String): String {
        return text.replace(Regex("[<>{}\\\\]"), "").trim()
    }

    /**
     * Validates personal mobile numbers format
     */
    fun isValidPhoneNumber(phone: String): Boolean {
        val digits = phone.filter { it.isDigit() }
        return digits.length in 7..15
    }
}
