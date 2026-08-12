package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.BroadcastListEntity
import com.example.data.entity.ContactEntity
import com.example.ui.theme.CardBorder3D
import com.example.ui.theme.CardElevated3D
import com.example.ui.theme.CardSurface3D
import com.example.ui.theme.EmeraldSuccess3D
import com.example.ui.theme.HighlightBorder3D
import com.example.ui.theme.PrimaryBlue3D
import com.example.ui.viewmodel.BroadcastViewModel
import com.example.util.DeviceContactItem
import com.example.util.DeviceContactsHelper
import com.example.util.LanguageManager

@Composable
fun BroadcastListScreen(
    viewModel: BroadcastViewModel
) {
    val context = LocalContext.current
    val lists by viewModel.allLists.collectAsState()
    val allContacts by viewModel.allContacts.collectAsState()
    val selectedListId by viewModel.selectedListId.collectAsState()

    var showCreateListDialog by remember { mutableStateOf(false) }
    var showAddContactDialog by remember { mutableStateOf(false) }
    var showBatchImportDialog by remember { mutableStateOf(false) }
    var showDeviceContactsDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val selectedList = lists.find { it.id == selectedListId }

    val filteredContacts = if (selectedListId != null) {
        allContacts.filter { it.listId == selectedListId && (it.name.contains(searchQuery, true) || it.phoneNumber.contains(searchQuery)) }
    } else {
        allContacts.filter { it.name.contains(searchQuery, true) || it.phoneNumber.contains(searchQuery) }
    }

    // Direct Native Contact Picker Launcher
    val singleContactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact()
    ) { contactUri: Uri? ->
        if (contactUri != null && selectedListId != null) {
            val contactItem = DeviceContactsHelper.getContactFromUri(context, contactUri)
            if (contactItem != null) {
                viewModel.addContact(selectedListId!!, contactItem.name, contactItem.phoneNumber, null)
                Toast.makeText(context, "Added '${contactItem.name}' (${contactItem.phoneNumber})", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Could not retrieve phone number for selected contact", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Permission launcher for READ_CONTACTS
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showDeviceContactsDialog = true
        } else {
            Toast.makeText(context, "Contacts Permission required to sync saved contacts", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        floatingActionButton = {
            if (selectedList != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FloatingActionButton(
                        onClick = {
                            if (DeviceContactsHelper.hasContactsPermission(context)) {
                                singleContactPickerLauncher.launch(null)
                            } else {
                                permissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                            }
                        },
                        containerColor = PrimaryBlue3D,
                        contentColor = Color.White,
                        modifier = Modifier
                            .shadow(8.dp, RoundedCornerShape(16.dp))
                            .testTag("pick_contact_fab")
                    ) {
                        Icon(imageVector = Icons.Default.ContactPhone, contentDescription = "Pick Phone Contact")
                    }

                    FloatingActionButton(
                        onClick = {
                            if (DeviceContactsHelper.hasContactsPermission(context)) {
                                showDeviceContactsDialog = true
                            } else {
                                permissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = Color.White,
                        modifier = Modifier
                            .shadow(8.dp, RoundedCornerShape(16.dp))
                            .testTag("device_contacts_fab")
                    ) {
                        Icon(imageVector = Icons.Default.Contacts, contentDescription = "Device Contacts Sync")
                    }

                    FloatingActionButton(
                        onClick = { showBatchImportDialog = true },
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.White,
                        modifier = Modifier
                            .shadow(8.dp, RoundedCornerShape(16.dp))
                            .testTag("batch_import_fab")
                    ) {
                        Icon(imageVector = Icons.Default.PostAdd, contentDescription = "Batch Import")
                    }

                    FloatingActionButton(
                        onClick = { showAddContactDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        modifier = Modifier
                            .shadow(8.dp, RoundedCornerShape(16.dp))
                            .testTag("add_contact_fab")
                    ) {
                        Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Add Contact")
                    }
                }
            } else {
                FloatingActionButton(
                    onClick = { showCreateListDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(16.dp))
                        .testTag("create_list_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Create List")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedList != null) {
                    IconButton(onClick = { viewModel.selectList(null) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedList?.name ?: LanguageManager.getString("Broadcast Lists & Contacts", "قوائم البث والاتصالات"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = selectedList?.description ?: LanguageManager.getString("Manage unlimited recipient numbers and sync device contacts", "إدارة أرقام المستلمين غير المحدودة ومزامنة جهات اتصال الهاتف"),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_contacts_field"),
                placeholder = {
                    Text(
                        if (selectedList != null)
                            LanguageManager.getString("Search in ${selectedList.name}...", "بحث في ${selectedList.name}...")
                        else
                            LanguageManager.getString("Search all contacts or lists...", "البحث في جميع القوائم..."),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = PrimaryBlue3D) },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedList == null) {
                // List View with 3D Depth Cards
                if (lists.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = LanguageManager.getString("No broadcast lists created. Tap '+' to build your first list.", "لا توجد قوائم بث. انقر فوق '+' لإنشاء قائمة."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(lists) { list ->
                            val listContactCount = allContacts.count { it.listId == list.id }
                            BroadcastListItem3DCard(
                                list = list,
                                contactCount = listContactCount,
                                onClick = { viewModel.selectList(list.id) },
                                onDelete = { viewModel.deleteList(list) }
                            )
                        }
                    }
                }
            } else {
                // Showing contacts for selected list
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${LanguageManager.getString("Saved Contacts", "جهات الاتصال")} (${filteredContacts.size})",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color.White
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Direct System Phone Picker Button
                            Button(
                                onClick = {
                                    if (DeviceContactsHelper.hasContactsPermission(context)) {
                                        singleContactPickerLauncher.launch(null)
                                    } else {
                                        permissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D),
                                shape = RoundedCornerShape(10.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                            ) {
                                Icon(Icons.Default.ContactPhone, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(LanguageManager.getString("Pick Contact", "اختيار جهة"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            // Device Contacts Sync Button
                            Button(
                                onClick = {
                                    if (DeviceContactsHelper.hasContactsPermission(context)) {
                                        showDeviceContactsDialog = true
                                    } else {
                                        permissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                shape = RoundedCornerShape(10.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                            ) {
                                Icon(Icons.Default.Contacts, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(LanguageManager.getString("Sync All", "مزامنة الكل"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (filteredContacts.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardSurface3D),
                            border = BorderStroke(1.dp, CardBorder3D)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.ContactPhone, contentDescription = null, tint = PrimaryBlue3D, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = LanguageManager.getString("No contacts in this list yet.", "لا توجد جهات اتصال في هذه القائمة."),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = LanguageManager.getString("Click 'Pick Contact' or 'Sync All' to load contacts directly from your phone.", "انقر فوق 'اختيار جهة' أو 'مزامنة الكل' لتحميل جهات الاتصال من هاتفك."),
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredContacts) { contact ->
                                ContactItem3DCard(
                                    contact = contact,
                                    onDelete = { viewModel.deleteContact(contact) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog: Create List
    if (showCreateListDialog) {
        CreateListDialog(
            onDismiss = { showCreateListDialog = false },
            onCreate = { name, desc, color ->
                viewModel.createList(name, desc, color)
                showCreateListDialog = false
            }
        )
    }

    // Dialog: Add Single Contact
    if (showAddContactDialog && selectedListId != null) {
        AddContactDialog(
            onDismiss = { showAddContactDialog = false },
            onAdd = { name, phone, email ->
                viewModel.addContact(selectedListId!!, name, phone, email)
                showAddContactDialog = false
            }
        )
    }

    // Dialog: Batch Import Mobile Numbers
    if (showBatchImportDialog && selectedListId != null) {
        BatchImportDialog(
            onDismiss = { showBatchImportDialog = false },
            onImport = { rawText ->
                viewModel.importBatchNumbers(selectedListId!!, rawText) { count ->
                    showBatchImportDialog = false
                    Toast.makeText(context, "Imported $count contacts!", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // Dialog: Phone Device Contacts Import Dialog
    if (showDeviceContactsDialog && selectedListId != null) {
        DeviceContactsImportDialog(
            onDismiss = { showDeviceContactsDialog = false },
            onImportSelected = { selectedContacts ->
                val batchText = selectedContacts.joinToString("\n") { "${it.name} : ${it.phoneNumber}" }
                viewModel.importBatchNumbers(selectedListId!!, batchText) { count ->
                    showDeviceContactsDialog = false
                    Toast.makeText(context, "Synced $count contacts from phone!", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
fun DeviceContactsImportDialog(
    onDismiss: () -> Unit,
    onImportSelected: (List<DeviceContactItem>) -> Unit
) {
    val context = LocalContext.current
    var deviceContacts by remember { mutableStateOf<List<DeviceContactItem>>(emptyList()) }
    var filterText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    val selectedItems = remember { mutableStateListOf<DeviceContactItem>() }

    LaunchedEffect(Unit) {
        val fetched = DeviceContactsHelper.fetchDeviceContacts(context)
        deviceContacts = fetched
        isLoading = false
    }

    val displayList = deviceContacts.filter {
        it.name.contains(filterText, ignoreCase = true) || it.phoneNumber.contains(filterText)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = LanguageManager.getString("Mobile Phone Contacts", "جهات اتصال الهاتف المحمول"),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = Color.White
                )
                Text(
                    text = LanguageManager.getString("Select contacts saved on your phone to add into broadcast list:", "اختر جهات الاتصال المحفوظة على هاتفك:"),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(modifier = Modifier.height(360.dp)) {
                OutlinedTextField(
                    value = filterText,
                    onValueChange = { filterText = it },
                    placeholder = { Text(LanguageManager.getString("Filter name/number...", "فلترة الاسم أو الرقم...")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            selectedItems.clear()
                            selectedItems.addAll(displayList)
                        }
                    ) {
                        Text(LanguageManager.getString("Select All", "تحديد الكل"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue3D)
                    }

                    TextButton(
                        onClick = { selectedItems.clear() }
                    ) {
                        Text(LanguageManager.getString("Deselect All", "إلغاء تحديد الكل"), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(LanguageManager.getString("Loading saved contacts...", "جاري تحميل جهات الاتصال..."), color = Color.White)
                    }
                } else if (displayList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(LanguageManager.getString("No contacts found on device", "لم يتم العثور على جهات اتصال"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(displayList) { item ->
                            val isChecked = selectedItems.contains(item)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (isChecked) selectedItems.remove(item) else selectedItems.add(item)
                                    },
                                color = if (isChecked) PrimaryBlue3D.copy(alpha = 0.2f) else CardElevated3D,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (isChecked) HighlightBorder3D else CardBorder3D)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            if (checked) selectedItems.add(item) else selectedItems.remove(item)
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(text = item.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                                        Text(text = item.phoneNumber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = EmeraldSuccess3D)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onImportSelected(selectedItems) },
                enabled = selectedItems.isNotEmpty(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D)
            ) {
                Text("${LanguageManager.getString("Import Selected", "استيراد المحددة")} (${selectedItems.size})", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(LanguageManager.getString("Cancel", "إلغاء")) }
        }
    )
}

@Composable
fun BroadcastListItem3DCard(
    list: BroadcastListEntity,
    contactCount: Int,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .testTag("list_card_${list.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface3D),
        border = BorderStroke(1.dp, CardBorder3D)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(
                        try {
                            Color(android.graphics.Color.parseColor(list.colorHex))
                        } catch (e: Exception) {
                            PrimaryBlue3D
                        }
                    )
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = list.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                if (list.description.isNotBlank()) {
                    Text(
                        text = list.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                color = PrimaryBlue3D.copy(alpha = 0.2f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, HighlightBorder3D.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "$contactCount ${LanguageManager.getString("Numbers", "رقم")}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryBlue3D
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete List",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ContactItem3DCard(
    contact: ContactEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp))
            .testTag("contact_item_${contact.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardElevated3D),
        border = BorderStroke(1.dp, CardBorder3D)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue3D.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = PrimaryBlue3D,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
                Text(
                    text = contact.phoneNumber,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = EmeraldSuccess3D
                )
                if (!contact.email.isNullOrBlank()) {
                    Text(text = contact.email!!, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Contact",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun CreateListDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("#3B82F6") }

    val colorOptions = listOf("#3B82F6", "#06B6D4", "#10B981", "#F59E0B", "#EC4899", "#8B5CF6")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(LanguageManager.getString("Create Broadcast List", "إنشاء قائمة بث جديدة"), fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(LanguageManager.getString("List Name (e.g. VIP Clients)", "اسم القائمة (مثال: العملاء)")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("list_name_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(LanguageManager.getString("Description (Optional)", "الوصف (اختياري)")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(LanguageManager.getString("Select Tag Color:", "اختر لون القائمة:"), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colorOptions.forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .clickable { selectedColor = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name, description, selectedColor) },
                modifier = Modifier.testTag("submit_create_list"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D)
            ) {
                Text(LanguageManager.getString("Create List", "إنشاء القائمة"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(LanguageManager.getString("Cancel", "إلغاء")) }
        }
    )
}

@Composable
fun AddContactDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(LanguageManager.getString("Add Single Contact", "إضافة جهة اتصال واحدة"), fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(LanguageManager.getString("Name", "الاسم")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_name_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(LanguageManager.getString("Mobile Number", "رقم الهاتف المحمول")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_phone_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(LanguageManager.getString("Email (Optional)", "البريد الإلكتروني (اختياري)")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (phone.isNotBlank()) onAdd(name.ifBlank { "Contact" }, phone, email) },
                modifier = Modifier.testTag("submit_add_contact"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D)
            ) {
                Text(LanguageManager.getString("Add Contact", "إضافة"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(LanguageManager.getString("Cancel", "إلغاء")) }
        }
    )
}

@Composable
fun BatchImportDialog(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit
) {
    var rawInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(LanguageManager.getString("Batch Paste Numbers", "لصق أرقام متعددة"), fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column {
                Text(
                    text = LanguageManager.getString("Paste multiple phone numbers below (separated by line, comma, or format 'Name : Phone'):", "قم بلصق أرقام متعددة أدناه (مفصولة بسطر أو فاصلة أو تنسيق 'الاسم : الرقم'):"),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = rawInput,
                    onValueChange = { rawInput = it },
                    placeholder = { Text("01711223344\nMohammed : 96512345678\n96598765432, 96555555555") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .testTag("batch_input_field"),
                    maxLines = 8
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (rawInput.isNotBlank()) onImport(rawInput) },
                modifier = Modifier.testTag("submit_batch_import"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue3D)
            ) {
                Text(LanguageManager.getString("Import Numbers", "استيراد الأرقام"), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(LanguageManager.getString("Cancel", "إلغاء")) }
        }
    )
}
