package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.repository.BroadcastRepository
import com.example.ui.screens.BroadcastListScreen
import com.example.ui.screens.CampaignComposerScreen
import com.example.ui.screens.CampaignDetailDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ProfileSecurityDialog
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.SecurityPinLockScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.screens.WhatsAppBroadcastScreen
import com.example.ui.theme.BroadcastListTheme
import com.example.ui.theme.EmeraldSuccess3D
import com.example.ui.viewmodel.BroadcastViewModel
import com.example.ui.viewmodel.BroadcastViewModelFactory
import com.example.util.AppLanguage
import com.example.util.AppStrings
import com.example.util.LanguageManager
import com.example.util.UserProfileManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BroadcastListTheme {
                MainAppScreen()
            }
        }
    }
}

enum class NavigationTab(val enTitle: String, val arTitle: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", "الرئيسية", Icons.Default.Dashboard),
    LISTS("Lists", "القوائم", Icons.Default.ListAlt),
    COMPOSER("Send", "إرسال", Icons.AutoMirrored.Filled.Send),
    WHATSAPP("WhatsApp", "واتساب", Icons.Default.Chat),
    TEMPLATES("Templates", "القوالب", Icons.Default.FormatQuote)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isRegistered by remember { mutableStateOf(UserProfileManager.isRegistered(context)) }
    var isAppUnlocked by remember { mutableStateOf(!UserProfileManager.isSecurityEnabled(context)) }
    var showProfileDialog by remember { mutableStateOf(false) }

    val database = remember { AppDatabase.getDatabase(context, coroutineScope) }
    val repository = remember { BroadcastRepository(database.broadcastDao()) }
    val viewModel: BroadcastViewModel = viewModel(
        factory = BroadcastViewModelFactory(repository)
    )

    var currentTab by remember { mutableStateOf(NavigationTab.DASHBOARD) }
    var selectedCampaignIdForDetail by remember { mutableStateOf<Long?>(null) }

    if (!isRegistered) {
        RegistrationScreen(
            onRegistrationComplete = {
                isRegistered = true
                isAppUnlocked = !UserProfileManager.isSecurityEnabled(context)
            }
        )
        return
    }

    if (!isAppUnlocked) {
        SecurityPinLockScreen(
            onUnlocked = {
                isAppUnlocked = true
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = AppStrings.appTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                actions = {
                    // Profile & Security Dialog Button
                    IconButton(
                        onClick = { showProfileDialog = true },
                        modifier = Modifier.testTag("profile_security_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Profile & Security",
                            tint = EmeraldSuccess3D
                        )
                    }

                    // Language switcher button (English / Kuwait Arabic)
                    OutlinedButton(
                        onClick = {
                            val nextLang = if (LanguageManager.currentLanguage == AppLanguage.ENGLISH)
                                AppLanguage.KUWAIT_ARABIC
                            else
                                AppLanguage.ENGLISH
                            LanguageManager.setLanguage(nextLang)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("language_switch_button")
                    ) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = "Language", modifier = Modifier.padding(end = 4.dp))
                        Text(
                            text = if (LanguageManager.currentLanguage == AppLanguage.ENGLISH) "العربية 🇰🇼" else "English 🇺🇸",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.enTitle) },
                        label = {
                            Text(
                                text = if (LanguageManager.currentLanguage == AppLanguage.KUWAIT_ARABIC) tab.arTitle else tab.enTitle,
                                fontSize = 10.sp
                            )
                        },
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                NavigationTab.DASHBOARD -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToComposer = { currentTab = NavigationTab.COMPOSER },
                    onNavigateToLists = { currentTab = NavigationTab.LISTS },
                    onNavigateToTemplates = { currentTab = NavigationTab.TEMPLATES },
                    onSelectCampaign = { id -> selectedCampaignIdForDetail = id }
                )

                NavigationTab.LISTS -> BroadcastListScreen(
                    viewModel = viewModel
                )

                NavigationTab.COMPOSER -> CampaignComposerScreen(
                    viewModel = viewModel,
                    onCampaignCreated = { id ->
                        selectedCampaignIdForDetail = id
                    }
                )

                NavigationTab.WHATSAPP -> WhatsAppBroadcastScreen(
                    viewModel = viewModel
                )

                NavigationTab.TEMPLATES -> TemplatesScreen(
                    viewModel = viewModel
                )
            }

            // Profile & Security Settings Dialog
            if (showProfileDialog) {
                ProfileSecurityDialog(
                    onDismiss = { showProfileDialog = false }
                )
            }

            // Campaign Detail Dialog overlay if selected
            selectedCampaignIdForDetail?.let { campaignId ->
                CampaignDetailDialog(
                    campaignId = campaignId,
                    viewModel = viewModel,
                    onDismiss = { selectedCampaignIdForDetail = null }
                )
            }
        }
    }
}
