package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CampaignEntity
import com.example.ui.theme.CardBorder3D
import com.example.ui.theme.CardElevated3D
import com.example.ui.theme.CardSurface3D
import com.example.ui.theme.EmeraldGradientEnd
import com.example.ui.theme.EmeraldGradientStart
import com.example.ui.theme.EmeraldSuccess3D
import com.example.ui.theme.HighlightBorder3D
import com.example.ui.theme.PrimaryBlue3D
import com.example.ui.theme.PrimaryGradientEnd
import com.example.ui.theme.PrimaryGradientStart
import com.example.ui.viewmodel.BroadcastViewModel
import com.example.util.AppStrings
import com.example.util.LanguageManager

@Composable
fun DashboardScreen(
    viewModel: BroadcastViewModel,
    onNavigateToComposer: () -> Unit,
    onNavigateToLists: () -> Unit,
    onNavigateToTemplates: () -> Unit,
    onSelectCampaign: (Long) -> Unit
) {
    val lists by viewModel.allLists.collectAsState()
    val totalContacts by viewModel.totalContacts.collectAsState()
    val campaigns by viewModel.allCampaigns.collectAsState()

    val totalSent = campaigns.sumOf { it.sentCount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero 3D Gradient Header Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(22.dp))
                    .testTag("hero_dashboard_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, HighlightBorder3D.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(PrimaryGradientStart, PrimaryGradientEnd)
                            ),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(22.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = AppStrings.appTitle,
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = LanguageManager.getString("High-Performance Unlimited Broadcast Engine", "محرك إرسال البث عالي الأداء المباشر"),
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Broadcast Icon",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = LanguageManager.getString(
                                "Send unlimited Text, Voice Notes, & Media to all your saved device contacts simultaneously via Direct SMS or WhatsApp.",
                                "إرسال رسائل نصية وملاحظات صوتية ووسائط غير محدودة إلى جميع جهات اتصال الهاتف المحفوظة عبر SMS أو واتساب المباشر."
                            ),
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = onNavigateToComposer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(6.dp, RoundedCornerShape(14.dp))
                                .testTag("start_broadcast_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = PrimaryGradientStart
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = LanguageManager.getString("Create Unlimited Broadcast", "إنشاء بث غير محدود جديد"),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // Quick Stats Row (3D Tactile Cards)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardStatCard3D(
                    title = LanguageManager.getString("Total Lists", "القوائم"),
                    value = "${lists.size}",
                    icon = Icons.Default.ListAlt,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToLists
                )

                DashboardStatCard3D(
                    title = LanguageManager.getString("Total Contacts", "الاتصالات"),
                    value = "$totalContacts",
                    icon = Icons.Default.People,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToLists
                )

                DashboardStatCard3D(
                    title = LanguageManager.getString("Total Sent", "المرسل"),
                    value = "$totalSent",
                    icon = Icons.Default.CheckCircle,
                    modifier = Modifier.weight(1f),
                    onClick = {}
                )
            }
        }

        // Active Broadcast Engine Progress
        item {
            val activeCampaign = campaigns.find { it.status == "SENDING" }
            if (activeCampaign != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = CardSurface3D),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, HighlightBorder3D)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldSuccess3D)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = LanguageManager.getString("Active Broadcast Engine", "محرك إرسال البث النشط"),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }

                            Text(
                                text = "${activeCampaign.sentCount} / ${activeCampaign.totalRecipients}",
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryBlue3D,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val progress = if (activeCampaign.totalRecipients > 0)
                            activeCampaign.sentCount.toFloat() / activeCampaign.totalRecipients
                        else 0f

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PrimaryBlue3D,
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "${LanguageManager.getString("Dispatching to:", "جاري الإرسال لـ:")} '${activeCampaign.listName}'",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick Features 3D Cards
        item {
            Text(
                text = LanguageManager.getString("Quick Features", "الميزات السريعة"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton3D(
                    title = LanguageManager.getString("Phone Contacts", "جهات اتصال الهاتف"),
                    subtitle = LanguageManager.getString("Sync saved numbers", "مزامنة أرقام الهاتف"),
                    icon = Icons.Default.Contacts,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToLists
                )

                QuickActionButton3D(
                    title = LanguageManager.getString("Voice & Templates", "الصوت والقوالب"),
                    subtitle = LanguageManager.getString("Record or template", "تسجيل وقوالب رسائل"),
                    icon = Icons.Default.Mic,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToTemplates
                )
            }
        }

        // Broadcast History List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = LanguageManager.getString("Recent Broadcast History", "سجل حملات البث الحديثة"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (campaigns.isEmpty()) {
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
                            text = LanguageManager.getString("No broadcasts launched yet. Start your first broadcast!", "لم يتم إطلاق أي بث بعد. ابدأ أول بث لك!"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    campaigns.take(5).forEach { campaign ->
                        CampaignHistory3DCard(
                            campaign = campaign,
                            onClick = { onSelectCampaign(campaign.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardStatCard3D(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .testTag("stat_card_$title"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface3D),
        border = BorderStroke(1.dp, CardBorder3D)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryBlue3D,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun QuickActionButton3D(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .shadow(6.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardElevated3D),
        border = BorderStroke(1.dp, CardBorder3D)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue3D.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryBlue3D,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = Color.White)
                Text(text = subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun CampaignHistory3DCard(
    campaign: CampaignEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .testTag("campaign_card_${campaign.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface3D),
        border = BorderStroke(1.dp, CardBorder3D)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            when (campaign.status) {
                                "COMPLETED" -> EmeraldSuccess3D.copy(alpha = 0.2f)
                                else -> PrimaryBlue3D.copy(alpha = 0.2f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (campaign.mediaType) {
                            "AUDIO" -> Icons.Default.Audiotrack
                            "VIDEO" -> Icons.Default.Movie
                            else -> Icons.AutoMirrored.Filled.Send
                        },
                        contentDescription = null,
                        tint = when (campaign.status) {
                            "COMPLETED" -> EmeraldSuccess3D
                            else -> PrimaryBlue3D
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(text = campaign.title, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Color.White)
                    Text(
                        text = "${campaign.listName} • ${campaign.totalRecipients} ${LanguageManager.getString("contacts", "جهات")}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                color = when (campaign.status) {
                    "COMPLETED" -> EmeraldSuccess3D.copy(alpha = 0.2f)
                    else -> PrimaryBlue3D.copy(alpha = 0.2f)
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${campaign.sentCount}/${campaign.totalRecipients}",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = when (campaign.status) {
                        "COMPLETED" -> EmeraldSuccess3D
                        else -> PrimaryBlue3D
                    }
                )
            }
        }
    }
}
