package com.example.ui.screens

import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.entity.BroadcastListEntity
import com.example.data.entity.ContactEntity
import com.example.ui.theme.CardBorder3D
import com.example.ui.theme.CardElevated3D
import com.example.ui.theme.CardSurface3D
import com.example.ui.theme.EmeraldSuccess3D
import com.example.ui.theme.PrimaryBlue3D
import com.example.ui.viewmodel.BroadcastViewModel
import com.example.util.AudioPlayerHelper
import com.example.util.AudioRecorderHelper
import com.example.util.LanguageManager
import com.example.util.ShareHelper
import com.example.util.UserProfileManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsAppBroadcastScreen(
    viewModel: BroadcastViewModel
) {
    val context = LocalContext.current
    val lists by viewModel.allLists.collectAsState()
    val allContacts by viewModel.allContacts.collectAsState()
    val templates by viewModel.allTemplates.collectAsState()

    var selectedList by remember { mutableStateOf<BroadcastListEntity?>(lists.firstOrNull()) }
    var expandedListDropdown by remember { mutableStateOf(false) }

    var messageText by remember { mutableStateOf("") }
    var recordedAudioPath by remember { mutableStateOf<String?>(null) }

    // Live Voice Recorder
    val audioRecorder = remember { AudioRecorderHelper(context) }
    val audioPlayer = remember { AudioPlayerHelper() }
    var isRecordingLive by remember { mutableStateOf(false) }
    var isPlayingRecorded by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val file = audioRecorder.startRecording()
            if (file != null) {
                isRecordingLive = true
                Toast.makeText(context, LanguageManager.getString("Recording started...", "بدأ التسجيل..."), Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, LanguageManager.getString("Microphone permission required", "إذن الميكروفون مطلوب"), Toast.LENGTH_SHORT).show()
        }
    }

    val targetContacts = remember(selectedList, allContacts) {
        if (selectedList == null) allContacts else allContacts.filter { it.listId == selectedList?.id }
    }

    val finalPreviewMessage = remember(messageText) {
        ShareHelper.attachSenderSignatureIfNeeded(context, messageText)
    }

    Scaffold { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface3D),
                    border = BorderStroke(1.dp, CardBorder3D)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldSuccess3D.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, tint = EmeraldSuccess3D, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = LanguageManager.getString("WhatsApp Broadcast Studio", "استوديو بث واتساب المباشر"),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = LanguageManager.getString("Broadcast messages & voice notes like WhatsApp Broadcast Lists", "أرسل رسائل ومذكرات صوتية مثل قوائم بث واتساب"),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Registered Personal Sender Badge
                        Surface(
                            color = PrimaryBlue3D.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PrimaryBlue3D.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Shield, contentDescription = null, tint = EmeraldSuccess3D, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = "${LanguageManager.getString("Sender Mobile:", "رقم المحمول:")} ${UserProfileManager.getUserPhone(context)}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = EmeraldSuccess3D
                                        )
                                        Text(
                                            text = "${LanguageManager.getString("Sender Name:", "اسم المرسل:")} ${UserProfileManager.getUserName(context)}",
                                            fontSize = 10.sp,
                                            color = Color.White
                                        )
                                    }
                                }

                                Surface(
                                    color = EmeraldSuccess3D.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = LanguageManager.getString("VERIFIED", "موثق"),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmeraldSuccess3D,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Step 1: Target WhatsApp Broadcast List
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface3D),
                    border = BorderStroke(1.dp, CardBorder3D)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = LanguageManager.getString("Step 1: Select Broadcast List", "الخطوة 1: اختيار قائمة البث"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryBlue3D
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ExposedDropdownMenuBox(
                            expanded = expandedListDropdown,
                            onExpandedChange = { expandedListDropdown = !expandedListDropdown }
                        ) {
                            OutlinedTextField(
                                value = selectedList?.name ?: LanguageManager.getString("All Registered Contacts", "جميع جهات الاتصال المسجلة"),
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedListDropdown) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                                    .testTag("whatsapp_list_dropdown"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            ExposedDropdownMenu(
                                expanded = expandedListDropdown,
                                onDismissRequest = { expandedListDropdown = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(LanguageManager.getString("All Contacts", "جميع جهات الاتصال") + " (${allContacts.size})") },
                                    onClick = {
                                        selectedList = null
                                        expandedListDropdown = false
                                    }
                                )
                                lists.forEach { list ->
                                    val count = allContacts.count { it.listId == list.id }
                                    DropdownMenuItem(
                                        text = { Text("${list.name} ($count)") },
                                        onClick = {
                                            selectedList = list
                                            expandedListDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Step 2: Message Text & Templates
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface3D),
                    border = BorderStroke(1.dp, CardBorder3D)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = LanguageManager.getString("Step 2: Compose Broadcast Message", "الخطوة 2: كتابة رسالة البث"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PrimaryBlue3D
                            )

                            if (templates.isNotEmpty()) {
                                OutlinedButton(
                                    onClick = {
                                        messageText = templates.first().content
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.FormatQuote, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(LanguageManager.getString("Use Template", "استخدام قالب"), fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            label = { Text(LanguageManager.getString("Type WhatsApp Broadcast message... (supports {name})", "اكتب رسالة بث واتساب... (تدعم {name})")) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .testTag("whatsapp_message_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Live Voice Note Attachment
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!isRecordingLive) {
                                OutlinedButton(
                                    onClick = {
                                        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                            val file = audioRecorder.startRecording()
                                            if (file != null) {
                                                isRecordingLive = true
                                            }
                                        } else {
                                            micPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Mic, contentDescription = null, tint = EmeraldSuccess3D)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(LanguageManager.getString("Record Voice Note", "تسجيل ملاحظة صوتية"), fontSize = 12.sp)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        val path = audioRecorder.stopRecording()
                                        isRecordingLive = false
                                        if (path != null) {
                                            recordedAudioPath = path
                                            Toast.makeText(context, LanguageManager.getString("Voice note attached!", "تم إرفاق الملاحظة الصوتية!"), Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(LanguageManager.getString("Stop & Attach Voice", "إيقاف وإرفاق الصوت"), fontSize = 12.sp)
                                }
                            }
                        }

                        if (recordedAudioPath != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = EmeraldSuccess3D.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Audiotrack, contentDescription = null, tint = EmeraldSuccess3D)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = LanguageManager.getString("Recorded Audio Ready", "الملاحظة الصوتية المسجلة جاهزة"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldSuccess3D
                                        )
                                    }

                                    IconButton(onClick = {
                                        if (isPlayingRecorded) {
                                            audioPlayer.stopPlaying()
                                            isPlayingRecorded = false
                                        } else {
                                            audioPlayer.startPlaying(recordedAudioPath!!) { isPlayingRecorded = false }
                                            isPlayingRecorded = true
                                        }
                                    }) {
                                        Icon(
                                            imageVector = if (isPlayingRecorded) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play",
                                            tint = EmeraldSuccess3D
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Step 3: Signature Preview
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface3D),
                    border = BorderStroke(1.dp, CardBorder3D)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = LanguageManager.getString("Recipient View & Sender Signature Preview", "معاينة الرسالة وتوقيع الرقم لدى المستلم"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            color = Color(0xFF075E54).copy(alpha = 0.25f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldSuccess3D.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (finalPreviewMessage.isBlank()) "Your message preview will appear here..." else finalPreviewMessage,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Step 4: Dispatch Controls
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (messageText.isBlank()) {
                                Toast.makeText(context, LanguageManager.getString("Please enter a broadcast message", "الرجاء كتابة رسالة البث"), Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            ShareHelper.sendViaWhatsAppBroadcast(
                                context = context,
                                textMessage = messageText,
                                mediaUri = recordedAudioPath
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess3D),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("launch_whatsapp_broadcast_btn")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(LanguageManager.getString("Launch WhatsApp Broadcast", "إطلاق بث واتساب المباشر"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            item {
                Text(
                    text = "${LanguageManager.getString("Target List Recipients", "المستلمون المستهدفون في القائمة")} (${targetContacts.size}):",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }

            // Individual WhatsApp recipient links & status
            if (targetContacts.isEmpty()) {
                item {
                    Text(
                        text = LanguageManager.getString("No contacts in this broadcast list.", "لا توجد جهات اتصال في قائمة البث هذه."),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(targetContacts) { contact ->
                    WhatsAppContactItemCard(
                        contact = contact,
                        messageTemplate = messageText,
                        recordedAudioPath = recordedAudioPath
                    )
                }
            }
        }
    }
}

@Composable
fun WhatsAppContactItemCard(
    contact: ContactEntity,
    messageTemplate: String,
    recordedAudioPath: String?
) {
    val context = LocalContext.current
    val personalizedMessage = remember(messageTemplate, contact) {
        val base = if (messageTemplate.isBlank()) "Hello ${contact.name}" else messageTemplate.replace("{name}", contact.name)
        ShareHelper.attachSenderSignatureIfNeeded(context, base)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface3D),
        border = BorderStroke(1.dp, CardBorder3D)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White
                )
                Text(
                    text = contact.phoneNumber,
                    fontSize = 11.sp,
                    color = EmeraldSuccess3D,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = {
                    ShareHelper.openWhatsAppDirect(
                        context = context,
                        phoneNumber = contact.phoneNumber,
                        textMessage = personalizedMessage,
                        mediaUri = recordedAudioPath
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess3D.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
