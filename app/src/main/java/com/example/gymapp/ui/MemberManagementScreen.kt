package com.example.gymapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.gymapp.models.Member
import com.example.gymapp.utils.WhatsAppUtils

@Composable
fun MemberManagementScreen(
    members: List<Member>,
    onEditMember: (Member) -> Unit,
    onArchiveMember: (Member) -> Unit,
    onDeleteMember: (Member) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showArchived by remember { mutableStateOf(false) }

    val filteredMembers = members.filter {
        it.name.contains(searchQuery, ignoreCase = true) &&
        it.isArchived == showArchived
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (showArchived) "Archived Members" else "Active Members",
                style = MaterialTheme.typography.headlineSmall
            )
            TextButton(onClick = onBack) {
                Text("Back")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search Members") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            FilterChip(
                selected = showArchived,
                onClick = { showArchived = !showArchived },
                label = { Text("Archived") },
                leadingIcon = if (showArchived) {
                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                } else null
            )
        }

        LazyColumn {
            items(filteredMembers) { member ->
                MemberManagementItem(
                    member = member,
                    onEdit = { onEditMember(member) },
                    onArchive = { onArchiveMember(member) },
                    onDelete = { onDeleteMember(member) }
                )
            }
        }
    }
}

@Composable
fun MemberManagementItem(
    member: Member,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Member") },
            text = { Text("Are you sure you want to delete ${member.name}? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = member.name, style = MaterialTheme.typography.titleMedium)
                Text(text = member.phone, style = MaterialTheme.typography.bodySmall)
            }

            Row {
                if (!member.isArchived && member.receiveSummaries) {
                    IconButton(onClick = {
                        WhatsAppUtils.sendWorkoutSummary(context, member, emptyList())
                    }) {
                        Icon(Icons.Default.Email, contentDescription = "Send Summary", tint = Color(0xFF4CAF50))
                    }
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onArchive) {
                    Icon(
                        imageVector = if (member.isArchived) Icons.Default.Refresh else Icons.Default.Close,
                        contentDescription = if (member.isArchived) "Unarchive" else "Archive",
                        tint = if (member.isArchived) Color(0xFF4CAF50) else Color.Gray
                    )
                }
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                }
            }
        }
    }
}
