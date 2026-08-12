package com.example.util

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppLanguage(val displayName: String, val code: String, val isRtl: Boolean) {
    ENGLISH("English 🇺🇸", "en", false),
    KUWAIT_ARABIC("العربية (الكويت) 🇰🇼", "ar_KW", true)
}

object LanguageManager {
    var currentLanguage by mutableStateOf(AppLanguage.ENGLISH)
        private set

    fun setLanguage(lang: AppLanguage) {
        currentLanguage = lang
    }

    fun getString(en: String, ar: String): String {
        return if (currentLanguage == AppLanguage.KUWAIT_ARABIC) ar else en
    }
}

// Convenient helper functions for key strings across the app
object AppStrings {
    val appTitle: String
        get() = LanguageManager.getString("EchoCast Broadcast Manager", "مدير البث المباشر - الكويت")

    val tabDashboard: String
        get() = LanguageManager.getString("Dashboard", "الرئيسية")

    val tabLists: String
        get() = LanguageManager.getString("Broadcast Lists", "قوائم البث")

    val tabComposer: String
        get() = LanguageManager.getString("Send Message", "إرسال رسالة")

    val tabTemplates: String
        get() = LanguageManager.getString("Templates & Voice", "القوالب والصوت")

    val targetAudience: String
        get() = LanguageManager.getString("Target Audience List", "قائمة الجمهور المستهدف")

    val activeNumbers: String
        get() = LanguageManager.getString("Active Numbers", "أرقام نشطة")

    val composeMessage: String
        get() = LanguageManager.getString("Compose Message", "كتابة الرسالة")

    val broadcastNow: String
        get() = LanguageManager.getString("BROADCAST NOW (at least 30 contacts)", "إرسال البث الآن (30 جهة على الأقل)")

    val importDeviceContacts: String
        get() = LanguageManager.getString("Import Mobile Phone Contacts", "استيراد جهات اتصال الهاتف المحمول")

    val manualAddContact: String
        get() = LanguageManager.getString("Add / Type Number", "إضافة أو كتابة رقم")

    val pasteBatchNumbers: String
        get() = LanguageManager.getString("Paste Multi-Numbers", "لصق أرقام متعددة")

    val dispatchChannel: String
        get() = LanguageManager.getString("Dispatch Channel", "قناة الإرسال")

    val directSms: String
        get() = LanguageManager.getString("Direct SMS Message Box", "صندوق الرسائل القصيرة المباشر")

    val directWhatsApp: String
        get() = LanguageManager.getString("WhatsApp Direct Message", "رسالة واتساب مباشرة")

    val batchSize30: String
        get() = LanguageManager.getString("Batch 30 Contacts at once", "دفعة من 30 جهة اتصال دفعة واحدة")

    val deliveryStatusConfirmed: String
        get() = LanguageManager.getString("Read & Confirmed Status", "حالة القراءة والتأكيد")

    val confirmReadReceipt: String
        get() = LanguageManager.getString("Confirm Recipient Read Receipt", "تأكيد إيصال قراءة المستلم")
}
