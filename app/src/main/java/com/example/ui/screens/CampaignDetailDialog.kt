package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBorder3D
import com.example.ui.theme.CardElevated3D
import com.example.ui.theme.CardSurface3D
import com.example.ui.theme.EmeraldSuccess3D
import com.example.ui.theme.PrimaryBlue3D
import com.example.ui.viewmodel.BroadcastViewModel
import com.example.util.LanguageManager

@Composable
fun CampaignDetailDialog(
    campaignId: Long,
    viewModel: BroadcastViewModel,
    onDismiss: () -> Unit
) {
    val campaigns by viewModel.allCampaigns.collectAsState()
    val logs by viewModel.currentCampaignLogs.collectAsState()

    val campaign = campaigns.find { it.id == campaignId }

    LaunchedEffect(campaignId) {
        viewModel.loadCampaignLogs(campaignId)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = campaign?.title ?: LanguageManager.getString("Campaign Log Details", "تفاصيل سجل الحملة"),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color.White
                )
                Text(
                    text = "${LanguageManager.getString("Target List:", "القائمة المستهدفة:")} ${campaign?.listName ?: ""}",
                    fontSize = 12.sp,
                    color = PrimaryBlue3D,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(modifier = Modifier.height(360.dp)) {
                Surface(
                    color = CardElevated3D,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder3D),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${LanguageManager.getString("Dispatched:", "تم الإرسال:")} ${campaign?.sentCount ?: 0} / ${campaign?.totalRecipients ?: 0}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${LanguageManager.getString("Failed:", "فشل:")} ${campaign?.failedCount ?: 0}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            color = when (campaign?.status) {
                                "COMPLETED" -> EmeraldSuccess3D.copy(alpha = 0.2f)
                                else -> PrimaryBlue3D.copy(alpha = 0.2f)
                            },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = campaign?.status ?: "",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (campaign?.status == "COMPLETED") EmeraldSuccess3D else PrimaryBlue3D
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${LanguageManager.getString("Recipient Read Receipts", "إيصالات قراءة المستلمين")} (${logs.size}):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                    )

                    Button(
                        onClick = { viewModel.markAllLogsRead(campaignId) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess3D),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.MarkEmailRead, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(LanguageManager.getString("Confirm All Read", "تأكيد قراءة الكل"), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(logs) { log ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = CardSurface3D),
                            border = BorderStroke(1.dp, CardBorder3D)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = log.recipientName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    Text(text = log.phoneNumber, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = EmeraldSuccess3D)
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val (statusText, statusColor, icon) = when (log.status) {
                                        "READ_CONFIRMED" -> Triple(
                                            LanguageManager.getString("Read & Confirmed", "تم القراءة والتأكيد"),
                                            EmeraldSuccess3D,
                                            Icons.Default.DoneAll
                                        )
                                        "DELIVERED" -> Triple(
                                            LanguageManager.getString("Delivered", "تم التسليم"),
                                            PrimaryBlue3D,
                                            Icons.Default.CheckCircle
                                        )
                                        "SENT" -> Triple(
                                            LanguageManager.getString("Sent", "تم الإرسال"),
                                            PrimaryBlue3D,
                                            Icons.Default.Check
                                        )
                                        "FAILED" -> Triple(
                                            LanguageManager.getString("Failed", "فشل"),
                                            MaterialTheme.colorScheme.error,
                                            Icons.Default.Error
                                        )
                                        else -> Triple(
                                            LanguageManager.getString("Pending", "قيد الانتظار"),
                                            MaterialTheme.colorScheme.onSurfaceVariant,
                                            Icons.Default.Schedule
                                        )
                                    }

                                    IconButton(
                                        onClick = { viewModel.confirmLogReadStatus(log) }
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = "Confirm Read Status",
                                            modifier = Modifier.size(16.dp),
                                            tint = statusColor
                                        )
                                    }

                                    Surface(
                                        color = statusColor.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = statusText,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(LanguageManager.getString("Close", "إغلاق"), color = Color.White)
            }
        }
    )
}
