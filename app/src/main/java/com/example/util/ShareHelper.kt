package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object ShareHelper {

    /**
     * Appends sender identification signature (Name + Registered Personal Mobile Number)
     * so that recipients always know who sent the message and from which number.
     */
    fun attachSenderSignatureIfNeeded(context: Context, originalMessage: String): String {
        return if (UserProfileManager.isAppendSignatureEnabled(context) && UserProfileManager.isRegistered(context)) {
            val signature = UserProfileManager.formatSenderSignature(context)
            if (!originalMessage.contains(UserProfileManager.getUserPhone(context))) {
                originalMessage + signature
            } else {
                originalMessage
            }
        } else {
            originalMessage
        }
    }

    /**
     * Direct WhatsApp launch to specific recipient phone with sender identification.
     */
    fun openWhatsAppDirect(context: Context, phoneNumber: String?, textMessage: String, mediaUri: String? = null) {
        val finalMessage = attachSenderSignatureIfNeeded(context, textMessage)
        try {
            if (!phoneNumber.isNullOrBlank()) {
                val cleanNum = phoneNumber.replace("+", "").replace(" ", "").replace("-", "")
                val url = "https://api.whatsapp.com/send?phone=$cleanNum&text=${Uri.encode(finalMessage)}"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    setPackage("com.whatsapp")
                }
                context.startActivity(intent)
            } else {
                sendViaWhatsAppBroadcast(context, finalMessage, mediaUri)
            }
        } catch (e: Exception) {
            // Fallback to WhatsApp Business or generic browser/wa.me link
            try {
                val cleanNum = phoneNumber?.replace("+", "")?.replace(" ", "")?.replace("-", "") ?: ""
                val url = "https://wa.me/$cleanNum?text=${Uri.encode(finalMessage)}"
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(webIntent)
            } catch (ex: Exception) {
                shareGeneric(context, finalMessage, mediaUri)
            }
        }
    }

    /**
     * Send via WhatsApp Broadcast Chooser (supports com.whatsapp & com.whatsapp.w4b WhatsApp Business)
     */
    fun sendViaWhatsAppBroadcast(context: Context, textMessage: String, mediaUri: String? = null) {
        val finalMessage = attachSenderSignatureIfNeeded(context, textMessage)
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = if (mediaUri != null) "*/*" else "text/plain"
                putExtra(Intent.EXTRA_TEXT, finalMessage)
                if (mediaUri != null) {
                    putExtra(Intent.EXTRA_STREAM, Uri.parse(mediaUri))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                setPackage("com.whatsapp")
            }
            context.startActivity(Intent.createChooser(intent, "WhatsApp Broadcast Direct"))
        } catch (e: Exception) {
            shareGeneric(context, finalMessage, mediaUri)
        }
    }

    fun shareGeneric(context: Context, textMessage: String, mediaUri: String? = null) {
        val finalMessage = attachSenderSignatureIfNeeded(context, textMessage)
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = if (mediaUri != null) "*/*" else "text/plain"
                putExtra(Intent.EXTRA_TEXT, finalMessage)
                if (mediaUri != null) {
                    putExtra(Intent.EXTRA_STREAM, Uri.parse(mediaUri))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
            context.startActivity(Intent.createChooser(intent, "Share Broadcast Message"))
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open sharing app: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun openSmsAppWithNumbers(context: Context, phoneNumbers: List<String>, message: String) {
        val finalMessage = attachSenderSignatureIfNeeded(context, message)
        try {
            val recipients = phoneNumbers.joinToString(";")
            val uri = Uri.parse("smsto:$recipients")
            val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
                putExtra("sms_body", finalMessage)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Opening default SMS app for batch...", Toast.LENGTH_SHORT).show()
        }
    }
}
