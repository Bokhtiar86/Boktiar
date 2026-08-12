package com.example.ui.screens

import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.ui.theme.CardBorder3D
import com.example.ui.theme.CardElevated3D
import com.example.ui.theme.CardSurface3D
import com.example.ui.theme.EmeraldSuccess3D
import com.example.ui.theme.HighlightBorder3D
import com.example.ui.theme.PrimaryBlue3D
import com.example.ui.viewmodel.BroadcastViewModel
import com.example.util.AppStrings
import com.example.util.AudioPlayerHelper
import com.example.util.AudioRecorderHelper
import com.example.util.DeviceContactsHelper
import com.example.util.LanguageManager
import com.example.util.ShareHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampaignComposerScreen(
    viewModel: BroadcastViewModel,
    onCampaignCreated: (Long) -> Unit
) {
    val context = LocalContext.current
    val lists by viewModel.allLists.collectAsState()
    val allContacts by viewModel.allContacts.collectAsState()
    val templates by viewModel.allTemplates.collectAsState()
    val isSending by viewModel.isSending.collectAsState()

    var campaignTitle by remember { mutableStateOf("Broadcast ${System.currentTimeMillis() / 100000}") }
    var targetAudienceMode by remember { mutableStateOf("ALL_CONTACTS") } // ALL_CONTACTS, LIST_SPECIFIC, CUSTOM_NUMBERS
    var selectedList by remember { mutableStateOf<BroadcastListEntity?>(null) }
    var expandedDropdown by remember { mutableStateOf(false) }
    var customNumbersInput by remember { mutableStateOf("") }

    var messageText by remember { mutableStateOf("") }
    var selectedMediaType by remember { mutableStateOf("NONE") } // NONE, AUDIO, VIDEO, IMAGE
    var mediaUri by remember { mutableStateOf<String?>(null) }
    var mediaFileName by remember { mutableStateOf<String?>(null) }

    var intervalSeconds by remember { mutableFloatStateOf(2f) }
    var dispatchChannel by remember { mutableStateOf("DIRECT_SMS") } // DIRECT_SMS, WHATSAPP

    // Audio Recorder helper state
    val audioRecorder = remember { AudioRecorderHelper(context) }
    val audioPlayer = remember { AudioPlayerHelper() }
    var isRecordingLive by remember { mutableStateOf(false) }
    var isPlayingRecorded by remember { mutableStateOf(false) }

    // Direct Native Contact Picker Launcher
    val singleContactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { contactUri: Uri? ->
        if (contactUri != null) {
            val contactItem = DeviceContactsHelper.getContactFromUri(context, contactUri)
            if (contactItem != null) {
                if (customNumbersInput.isBlank()) {
                    customNumbersInput = contactItem.phoneNumber
                } else {
                    customNumbersInput += ", ${contactItem.phoneNumber}"
                }
                Toast.makeText(context, "Picked ${contactItem.name} (${contactItem.phoneNumber})", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val contactPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            singleContactPickerLauncher.launch(null)
        } else {
            Toast.makeText(context, "Permission required to access contacts", Toast.LENGTH_SHORT).show()
        }
    }

    // Media Pickers
    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            mediaUri = it.toString()
            mediaFileName = "Audio (${it.lastPathSegment ?: "file"})"
            selectedMediaType = "AUDIO"
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            mediaUri = it.toString()
            mediaFileName = "Video (${it.lastPathSegment ?: "file"})"
            selectedMediaType = "VIDEO"
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            mediaUri = it.toString()
            mediaFileName = "Photo (${it.lastPathSegment ?: "file"})"
            selectedMediaType = "IMAGE"
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val recordedFile = audioRecorder.startRecording()
            if (recordedFile != null) {
                isRecordingLive = true
                Toast.makeText(context, LanguageManager.getString("Recording started...", "بدأ التسجيل..."), Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, LanguageManager.getString("Microphone permission required", "إذن الميكروفون مطلوب"), Toast.LENGTH_SHORT).show()
        }
    }

    // Calculate recipient count
    val activeRecipientCount = when (targetAudienceMode) {
        "ALL_CONTACTS" -> allContacts.size
        "LIST_SPECIFIC" -> selectedList?.let { targetList -> allContacts.count { it.listId == targetList.id } } ?: 0
        "CUSTOM_NUMBERS" -> customNumbersInput.split(",", "\n").map { it.trim() }.filter { it.isNotBlank() }.size
        else -> 0
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Step 1: Select Target Audience (Unlimited Sending Options)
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
                    Text(
                        text = LanguageManager.getString("Step 1: Target Audience (Unlimited Dispatch)", "الخطوة 1: اختيار الجمهور المستهدف (إرسال غير محدود)"),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = targetAudienceMode == "ALL_CONTACTS",
                            onClick = { targetAudienceMode = "ALL_CONTACTS" },
                            label = { Text(LanguageManager.getString("All Contacts", "جميع الاتصالات"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )

                        FilterChip(
                            selected = targetAudienceMode == "LIST_SPECIFIC",
                            onClick = { targetAudienceMode = "LIST_SPECIFIC" },
                            label = { Text(LanguageManager.getString("By List", "حسب القائمة"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )

                        FilterChip(
                            selected = targetAudienceMode == "CUSTOM_NUMBERS",
                            onClick = { targetAudienceMode = "CUSTOM_NUMBERS" },
                            label = { Text(LanguageManager.getString("Custom Input", "إدخال مخصص"), fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (targetAudienceMode == "LIST_SPECIFIC") {
                        ExposedDropdownMenuBox(
                            expanded = expandedDropdown,
                            onExpandedChange = { expandedDropdown = !expandedDropdown }
                        ) {
                            OutlinedTextField(
                                value = selectedList?.name ?: LanguageManager.getString("Select Broadcast List...", "اختر قائمة البث..."),
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                                    .testTag("select_list_dropdown"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            ExposedDropdownMenu(
                                expanded = expandedDropdown,
                                onDismissRequest = { expandedDropdown = false }
                            ) {
                                lists.forEach { list ->
                                    val count = allContacts.count { it.listId == list.id }
                                    DropdownMenuItem(
                                        text = { Text("${list.name} ($count ${LanguageManager.getString("contacts", "جهات")})") },
                                        onClick = {
                                            selectedList = list
                                            expandedDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    } else if (targetAudienceMode == "CUSTOM_NUMBERS") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(LanguageManager.getString("Paste/Type Numbers:", "لصق أو كتابة الأرقام:"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)

                            Button(
                                onClick = {
                                    if (DeviceContactsHelper.hasContactsPermission(context)) {
                                        singleContactPickerLauncher.launch(null)
                                    } else {
                                        contactPermissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(LanguageManager.getString("Pick Contact", "اختيار جهة"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = customNumbersInput,
                            onValueChange = { customNumbersInput = it },
                            placeholder = { Text("01700000000, 96512345678, 96598765432") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            maxLines = 3,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = EmeraldSuccess3D.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldSuccess3D.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "${LanguageManager.getString("Unlimited Target Capacity:", "سعة مستهدفة غير محدودة:")} $activeRecipientCount ${LanguageManager.getString("Recipients Ready", "مستلم جهز للإرسال")}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldSuccess3D
                        )
                    }
                }
            }
        }

        // Step 2: Compose Message & Media Attachments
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
                    Text(
                        text = LanguageManager.getString("Step 2: Message & Multi-Media Attachments", "الخطوة 2: الرسالة والوسائط المرفقة"),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = LanguageManager.getString("Broadcast Format / Attachments:", "صيغة البث المرفقة:"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedMediaType == "NONE",
                            onClick = {
                                selectedMediaType = "NONE"
                                mediaUri = null
                                mediaFileName = null
                            },
                            label = { Text(LanguageManager.getString("Text", "نص")) },
                            leadingIcon = { Icon(Icons.Default.TextFields, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )

                        FilterChip(
                            selected = selectedMediaType == "AUDIO",
                            onClick = { audioPicker.launch("audio/*") },
                            label = { Text(LanguageManager.getString("Audio", "صوت")) },
                            leadingIcon = { Icon(Icons.Default.Audiotrack, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )

                        FilterChip(
                            selected = selectedMediaType == "VIDEO",
                            onClick = { videoPicker.launch("video/*") },
                            label = { Text(LanguageManager.getString("Video", "فيديو")) },
                            leadingIcon = { Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )

                        FilterChip(
                            selected = selectedMediaType == "IMAGE",
                            onClick = { imagePicker.launch("image/*") },
                            label = { Text(LanguageManager.getString("Photo", "صورة")) },
                            leadingIcon = { Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Voice Note Recording Card
                    Surface(
                        color = CardElevated3D,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder3D)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isRecordingLive) MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                            else PrimaryBlue3D.copy(alpha = 0.2f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = null,
                                        tint = if (isRecordingLive) MaterialTheme.colorScheme.error else PrimaryBlue3D,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = LanguageManager.getString("Record Voice Note", "تسجيل ملاحظة صوتية"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (isRecordingLive) LanguageManager.getString("Recording in progress...", "جاري التسجيل...")
                                        else LanguageManager.getString("Direct audio recording", "تسجيل صوتي مباشر"),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    if (isRecordingLive) {
                                        val recordedUri = audioRecorder.stopRecording()
                                        isRecordingLive = false
                                        if (recordedUri != null) {
                                            mediaUri = recordedUri.toString()
                                            mediaFileName = "Voice Note (${audioRecorder.lastFileName})"
                                            selectedMediaType = "AUDIO"
                                            Toast.makeText(context, LanguageManager.getString("Voice note attached!", "تم إرفاق الملاحظة الصوتية!"), Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                            val recordedFile = audioRecorder.startRecording()
                                            if (recordedFile != null) {
                                                isRecordingLive = true
                                                Toast.makeText(context, LanguageManager.getString("Recording started...", "بدأ التسجيل..."), Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            micPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isRecordingLive) MaterialTheme.colorScheme.error else PrimaryBlue3D
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRecordingLive) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isRecordingLive) LanguageManager.getString("Stop", "إيقاف") else LanguageManager.getString("Record", "تسجيل"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (selectedMediaType != "NONE" && mediaFileName != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = CardElevated3D,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HighlightBorder3D.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (selectedMediaType) {
                                            "AUDIO" -> Icons.Default.Audiotrack
                                            "VIDEO" -> Icons.Default.Movie
                                            else -> Icons.Default.Image
                                        },
                                        contentDescription = null,
                                        tint = PrimaryBlue3D
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(text = mediaFileName ?: "Attached File", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                        Text(text = "${LanguageManager.getString("Type:", "النوع:")} $selectedMediaType", fontSize = 10.sp, color = PrimaryBlue3D)
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        mediaUri = null
                                        mediaFileName = null
                                        selectedMediaType = "NONE"
                                    }
                                ) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (templates.isNotEmpty()) {
                        Text(text = LanguageManager.getString("Quick Templates:", "قوالب سريعة:"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(templates) { template ->
                                Surface(
                                    onClick = { messageText = template.content },
                                    shape = RoundedCornerShape(8.dp),
                                    color = CardElevated3D,
                                    border = BorderStroke(1.dp, CardBorder3D)
                                ) {
                                    Text(text = template.title, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 11.sp, color = Color.White)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = LanguageManager.getString("Broadcast Message Content:", "محتوى نص رسالة البث:"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            text = "+ Tag {name}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue3D,
                            modifier = Modifier.clickable { messageText += " {name}" }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = {
                            Text(LanguageManager.getString("Type your broadcast message here...\nTip: Use {name} for personalized contact greeting.", "اكتب رسالة البث الخاصة بك هنا...\nنصيحة: استخدم {name} للتخصيص."))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("campaign_message_input"),
                        maxLines = 6,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // Step 3: Dispatch Settings & Unlimited Dispatch Launch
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
                    Text(
                        text = LanguageManager.getString("Step 3: Unlimited Dispatch Settings", "الخطوة 3: إعدادات الإرسال غير المحدودة"),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = LanguageManager.getString("Dispatch Channel:", "قناة الإرسال:"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = dispatchChannel == "DIRECT_SMS",
                            onClick = { dispatchChannel = "DIRECT_SMS" },
                            label = { Text(LanguageManager.getString("Direct SMS Box", "صندوق SMS")) },
                            leadingIcon = { Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(14.dp)) },
                            modifier = Modifier.weight(1f)
                        )

                        FilterChip(
                            selected = dispatchChannel == "WHATSAPP",
                            onClick = { dispatchChannel = "WHATSAPP" },
                            label = { Text(LanguageManager.getString("WhatsApp Direct", "واتساب مباشر")) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = LanguageManager.getString("Inter-Message Delay", "المهلة بين الرسائل"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                            Text(text = LanguageManager.getString("Interval delay between recipients", "المهلة التأخيرية بين المستلمين"), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(text = "${intervalSeconds.toInt()} sec", fontWeight = FontWeight.Bold, color = PrimaryBlue3D)
                    }

                    Slider(
                        value = intervalSeconds,
                        onValueChange = { intervalSeconds = it },
                        valueRange = 1f..10f,
                        steps = 8
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Launch Unlimited Broadcast Button
                    Button(
                        onClick = {
                            if (messageText.isBlank()) {
                                Toast.makeText(context, LanguageManager.getString("Please enter a message text!", "يرجى إدخال نص الرسالة!"), Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val phoneNumbers = when (targetAudienceMode) {
                                "ALL_CONTACTS" -> allContacts.map { it.phoneNumber }
                                "LIST_SPECIFIC" -> {
                                    if (selectedList == null) {
                                        Toast.makeText(context, LanguageManager.getString("Please select a target list!", "يرجى اختيار قائمة!"), Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    allContacts.filter { it.listId == selectedList!!.id }.map { it.phoneNumber }
                                }
                                "CUSTOM_NUMBERS" -> {
                                    val numbers = customNumbersInput.split(",", "\n").map { it.trim() }.filter { it.isNotBlank() }
                                    if (numbers.isEmpty()) {
                                        Toast.makeText(context, LanguageManager.getString("Please enter target numbers!", "يرجى إدخال الأرقام!"), Toast.LENGTH_SHORT).show()
                                        return@Button
                                    }
                                    numbers
                                }
                                else -> emptyList()
                            }

                            if (phoneNumbers.isEmpty()) {
                                Toast.makeText(context, LanguageManager.getString("No target recipients selected!", "لم يتم تحديد أرقام مستهدفة!"), Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            if (dispatchChannel == "WHATSAPP") {
                                val firstPhone = phoneNumbers.firstOrNull()
                                ShareHelper.openWhatsAppDirect(context, firstPhone, messageText, mediaUri)
                            } else if (dispatchChannel == "DIRECT_SMS") {
                                ShareHelper.openSmsAppWithNumbers(context, phoneNumbers, messageText)
                            }

                            val targetListId = selectedList?.id ?: 1L
                            val targetListName = when (targetAudienceMode) {
                                "ALL_CONTACTS" -> "All Contacts (${phoneNumbers.size})"
                                "CUSTOM_NUMBERS" -> "Custom Numbers (${phoneNumbers.size})"
                                else -> selectedList?.name ?: "Broadcast"
                            }

                            viewModel.createCampaign(
                                title = campaignTitle.ifBlank { "Broadcast ${System.currentTimeMillis() / 100000}" },
                                listId = targetListId,
                                listName = targetListName,
                                messageText = messageText,
                                mediaType = selectedMediaType,
                                mediaUri = mediaUri,
                                intervalSeconds = intervalSeconds.toInt()
                            ) { campaignId ->
                                viewModel.startCampaignExecution(context, campaignId, isRealSms = (dispatchChannel == "DIRECT_SMS"))
                                onCampaignCreated(campaignId)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(8.dp, RoundedCornerShape(14.dp))
                            .testTag("start_broadcast_dispatch_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${AppStrings.broadcastNow} (${activeRecipientCount} ${LanguageManager.getString("Numbers", "رقم")})",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
