package com.example.ui.screens

import android.content.pm.PackageManager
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.entity.MessageTemplateEntity
import com.example.ui.theme.CardBorder3D
import com.example.ui.theme.CardElevated3D
import com.example.ui.theme.CardSurface3D
import com.example.ui.theme.EmeraldSuccess3D
import com.example.ui.theme.HighlightBorder3D
import com.example.ui.theme.PrimaryBlue3D
import com.example.ui.viewmodel.BroadcastViewModel
import com.example.util.AudioPlayerHelper
import com.example.util.AudioRecorderHelper
import com.example.util.LanguageManager

@Composable
fun TemplatesScreen(
    viewModel: BroadcastViewModel
) {
    val context = LocalContext.current
    val templates by viewModel.allTemplates.collectAsState()

    var showCreateTemplateDialog by remember { mutableStateOf(false) }

    // Live Voice Recorder state
    val audioRecorder = remember { AudioRecorderHelper(context) }
    val audioPlayer = remember { AudioPlayerHelper() }
    var isRecordingLive by remember { mutableStateOf(false) }
    var recordedAudioPath by remember { mutableStateOf<String?>(null) }
    var isPlayingAudio by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val path = audioRecorder.startRecording()
            if (path != null) {
                isRecordingLive = true
                recordedAudioPath = null
                Toast.makeText(context, LanguageManager.getString("Recording started...", "بدأ التسجيل..."), Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, LanguageManager.getString("Microphone permission required", "إذن الميكروفون مطلوب"), Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateTemplateDialog = true },
                containerColor = PrimaryBlue3D,
                contentColor = Color.White,
                modifier = Modifier
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .testTag("add_template_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Template")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = LanguageManager.getString("Broadcast Templates & Voice Studio", "قوالب البث واستوديو الصوت"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = LanguageManager.getString("Manage reusable text templates and record voice notes", "إدارة قوالب النصوص القابلة لإعادة الاستخدام وتسجيل المذكرات الصوتية"),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Voice Studio Recorder 3D Card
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
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isRecordingLive) MaterialTheme.colorScheme.error.copy(alpha = 0.2f) else PrimaryBlue3D.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = null,
                                    tint = if (isRecordingLive) MaterialTheme.colorScheme.error else PrimaryBlue3D,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isRecordingLive)
                                        LanguageManager.getString("Live Audio Recording...", "جاري التسجيل المباشر...")
                                    else
                                        LanguageManager.getString("Voice Studio Recorder", "مسجل استوديو الصوت"),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = LanguageManager.getString("Record high quality voice notes for broadcasts", "تسجيل مذكرات صوتية عالية الجودة للبث"),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!isRecordingLive) {
                                Button(
                                    onClick = {
                                        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                            val path = audioRecorder.startRecording()
                                            if (path != null) {
                                                isRecordingLive = true
                                                recordedAudioPath = null
                                                Toast.makeText(context, LanguageManager.getString("Recording started...", "بدأ التسجيل..."), Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            micPermissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(LanguageManager.getString("Start Recording", "بدأ التسجيل"), fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = {
                                        val path = audioRecorder.stopRecording()
                                        isRecordingLive = false
                                        if (path != null) {
                                            recordedAudioPath = path
                                            Toast.makeText(context, LanguageManager.getString("Voice note saved!", "تم حفظ المذكرة الصوتية!"), Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(LanguageManager.getString("Stop Recording", "إيقاف التسجيل"), fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (recordedAudioPath != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = EmeraldSuccess3D.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, EmeraldSuccess3D.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Audiotrack, contentDescription = null, tint = EmeraldSuccess3D)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = LanguageManager.getString("Recorded Voice Note Ready", "المذكرة الصوتية المسجلة جاهزة"),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = EmeraldSuccess3D
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            if (isPlayingAudio) {
                                                audioPlayer.stopPlaying()
                                                isPlayingAudio = false
                                            } else {
                                                audioPlayer.startPlaying(recordedAudioPath!!) {
                                                    isPlayingAudio = false
                                                }
                                                isPlayingAudio = true
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow,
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

            item {
                Text(
                    text = LanguageManager.getString("Saved Message Templates", "قوالب الرسائل المحفوظة"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            if (templates.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface3D),
                        border = BorderStroke(1.dp, CardBorder3D)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = LanguageManager.getString("No templates saved. Click '+' to add one.", "لا توجد قوالب محفوظة. انقر فوق '+' لإضافة قالب."),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                items(templates) { template ->
                    TemplateItem3DCard(
                        template = template,
                        onDelete = { viewModel.deleteTemplate(template) }
                    )
                }
            }
        }
    }

    if (showCreateTemplateDialog) {
        CreateTemplateDialog(
            onDismiss = { showCreateTemplateDialog = false },
            onCreate = { title, content, category ->
                viewModel.createTemplate(title, content, category)
                showCreateTemplateDialog = false
            }
        )
    }
}

@Composable
fun TemplateItem3DCard(
    template: MessageTemplateEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .testTag("template_card_${template.id}"),
        shape = RoundedCornerShape(14.dp),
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
                    text = template.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = Color.White
                )

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Template",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = template.content,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CreateTemplateDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(LanguageManager.getString("Create Message Template", "إنشاء قالب رسالة جديد"), fontWeight = FontWeight.ExtraBold, color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(LanguageManager.getString("Template Title", "عنوان القالب")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("template_title_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(LanguageManager.getString("Message Content", "محتوى الرسالة")) },
                    placeholder = { Text("e.g. Hello {name}, welcome to our store!") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("template_content_input"),
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank() && content.isNotBlank()) onCreate(title, content, "General") },
                modifier = Modifier.testTag("submit_create_template"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(LanguageManager.getString("Save Template", "حفظ القالب"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(LanguageManager.getString("Cancel", "إلغاء")) }
        }
    )
}
