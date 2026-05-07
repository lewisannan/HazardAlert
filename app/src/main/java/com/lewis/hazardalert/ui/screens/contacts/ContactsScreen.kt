package com.lewis.hazardalert.ui.screens.contacts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lewis.hazardalert.database.AppDatabase
import com.lewis.hazardalert.models.EmergencyContact
import kotlinx.coroutines.launch

private val AccentR  = Color(0xFFF30707)
private val BgDark   = Color(0xFF0A0A0A)
private val CardBg   = Color(0xFF1A1A1A)

@Composable
fun ContactsScreen() {
    val context = LocalContext.current
    val db      = AppDatabase.getInstance(context)
    val scope   = rememberCoroutineScope()

    var contacts by remember { mutableStateOf(listOf<EmergencyContact>()) }
    var showSheet by remember { mutableStateOf(false) }
    var editing   by remember { mutableStateOf<EmergencyContact?>(null) }

    // Load contacts
    LaunchedEffect(Unit) {
        db.emergencyContactDao().getAllContacts().collect { contacts = it }
    }

    ContactsScreenContent(
        contacts = contacts,
        showSheet = showSheet,
        editing = editing,
        onAddClick = { editing = null; showSheet = true },
        onEditClick = { editing = it; showSheet = true },
        onDeleteClick = { scope.launch { db.emergencyContactDao().deleteContact(it) } },
        onDismissSheet = { showSheet = false; editing = null },
        onSaveContact = { contact ->
            scope.launch {
                if (editing == null) db.emergencyContactDao().insertContact(contact)
                else db.emergencyContactDao().updateContact(contact)
            }
            showSheet = false; editing = null
        }
    )
}

@Composable
fun ContactsScreenContent(
    contacts: List<EmergencyContact>,
    showSheet: Boolean,
    editing: EmergencyContact?,
    onAddClick: () -> Unit,
    onEditClick: (EmergencyContact) -> Unit,
    onDeleteClick: (EmergencyContact) -> Unit,
    onDismissSheet: () -> Unit,
    onSaveContact: (EmergencyContact) -> Unit
) {
    if (showSheet) {
        ContactBottomSheet(
            existing = editing,
            onDismiss = onDismissSheet,
            onSave = onSaveContact
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF1A0000), BgDark)))
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Emergency Contacts", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${contacts.size} contacts added", fontSize = 13.sp, color = Color(0x80FFFFFF))
                }
                FloatingActionButton(
                    onClick = onAddClick,
                    containerColor = AccentR,
                    modifier = Modifier.size(44.dp)
                ) { Icon(Icons.Default.Add, "Add", tint = Color.White) }
            }
        }

        if (contacts.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👥", fontSize = 48.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("No contacts yet", color = Color(0x80FFFFFF), fontSize = 16.sp)
                    Text("Add someone who should be notified\nin case of an emergency",
                        color = Color(0x55FFFFFF), fontSize = 13.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp, start = 32.dp, end = 32.dp))
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(contacts, key = { it.id }) { contact ->
                    ContactCard(
                        contact = contact,
                        onEdit = onEditClick,
                        onDelete = onDeleteClick
                    )
                }
            }
        }
    }
}

@Composable
fun ContactCard(
    contact: EmergencyContact,
    onEdit: (EmergencyContact) -> Unit,
    onDelete: (EmergencyContact) -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0x33F30707)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    contact.name.firstOrNull()?.uppercase() ?: "?",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF30707)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(contact.name, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 15.sp)
                    if (contact.isPrimary) {
                        Spacer(Modifier.width(6.dp))
                        Badge(containerColor = Color(0xFFF30707)) { Text("PRIMARY", fontSize = 9.sp) }
                    }
                }
                Text(contact.phone, color = Color(0x99FFFFFF), fontSize = 13.sp)
                if (contact.relationship.isNotBlank())
                    Text(contact.relationship, color = Color(0x66FFFFFF), fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                    if (contact.notifyViaSms)   ChipTag("SMS")
                    if (contact.notifyViaEmail) ChipTag("Email")
                    if (contact.notifyViaCall)  ChipTag("Call")
                }
            }

            Column {
                IconButton(onClick = { onEdit(contact) }) {
                    Icon(Icons.Default.Edit, "Edit", tint = Color(0x80FFFFFF), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onDelete(contact) }) {
                    Icon(Icons.Default.Delete, "Delete", tint = Color(0x80F30707), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun ChipTag(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0x22F30707))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) { Text(text, fontSize = 10.sp, color = Color(0xCCF30707)) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactBottomSheet(
    existing: EmergencyContact?,
    onDismiss: () -> Unit,
    onSave: (EmergencyContact) -> Unit
) {
    var name         by remember { mutableStateOf(existing?.name ?: "") }
    var phone        by remember { mutableStateOf(existing?.phone ?: "") }
    var relationship by remember { mutableStateOf(existing?.relationship ?: "") }
    var email        by remember { mutableStateOf(existing?.email ?: "") }
    var sms          by remember { mutableStateOf(existing?.notifyViaSms ?: true) }
    var call         by remember { mutableStateOf(existing?.notifyViaCall ?: false) }
    var emailNotif   by remember { mutableStateOf(existing?.notifyViaEmail ?: false) }
    var primary      by remember { mutableStateOf(existing?.isPrimary ?: false) }
    var error        by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E1E),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color(0x44FFFFFF)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                if (existing == null) "Add Emergency Contact" else "Edit Contact",
                fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White
            )
            Spacer(Modifier.height(16.dp))

            listOf(
                "Full Name" to name,
                "Phone Number" to phone,
                "Relationship" to relationship,
                "Email (optional)" to email
            ).forEachIndexed { i, (label, value) ->
                OutlinedTextField(
                    value = value,
                    onValueChange = { v -> when(i) { 0->name=v; 1->phone=v; 2->relationship=v; 3->email=v } },
                    label = { Text(label) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFF30707),
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        focusedLabelColor = Color(0xFFF30707),
                        unfocusedLabelColor = Color(0x66FFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(Modifier.height(10.dp))
            }

            // Notification toggles
            Text("Notify via:", fontSize = 13.sp, color = Color(0x80FFFFFF))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToggleChip("SMS", sms)   { sms = it }
                ToggleChip("Call", call)  { call = it }
                ToggleChip("Email", emailNotif) { emailNotif = it }
                ToggleChip("Primary", primary)  { primary = it }
            }

            if (error.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(error, color = Color(0xFFF30707), fontSize = 13.sp)
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    if (name.isBlank() || phone.isBlank()) { error = "Name and phone are required"; return@Button }
                    onSave(EmergencyContact(
                        id = existing?.id ?: 0,
                        name = name.trim(), phone = phone.trim(),
                        relationship = relationship.trim(), email = email.trim(),
                        notifyViaSms = sms, notifyViaCall = call,
                        notifyViaEmail = emailNotif, isPrimary = primary
                    ))
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF30707))
            ) { Text(if (existing == null) "Add Contact" else "Update Contact", fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
fun ToggleChip(label: String, selected: Boolean, onToggle: (Boolean) -> Unit) {
    FilterChip(
        selected = selected,
        onClick = { onToggle(!selected) },
        label = { Text(label, fontSize = 12.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0x33F30707),
            selectedLabelColor = Color(0xFFF30707),
            containerColor = Color(0x11FFFFFF),
            labelColor = Color(0x80FFFFFF)
        )
    )
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ContactsScreenPreview() {
    com.lewis.hazardalert.ui.theme.HazardAlertTheme {
        ContactsScreenContent(
            contacts = listOf(
                EmergencyContact(id = 1, name = "John Doe", phone = "+1234567890", relationship = "Brother", isPrimary = true, notifyViaSms = true),
                EmergencyContact(id = 2, name = "Jane Smith", phone = "+0987654321", relationship = "Friend", notifyViaCall = true, notifyViaEmail = true)
            ),
            showSheet = false,
            editing = null,
            onAddClick = {},
            onEditClick = {},
            onDeleteClick = {},
            onDismissSheet = {},
            onSaveContact = {}
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ContactsScreenEmptyPreview() {
    com.lewis.hazardalert.ui.theme.HazardAlertTheme {
        ContactsScreenContent(
            contacts = emptyList(),
            showSheet = false,
            editing = null,
            onAddClick = {},
            onEditClick = {},
            onDeleteClick = {},
            onDismissSheet = {},
            onSaveContact = {}
        )
    }
}
