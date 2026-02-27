package com.example.gymapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gymapp.models.Member
import com.example.gymapp.models.PaymentSchedule
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMemberScreen(
    memberToEdit: Member? = null,
    onMemberSaved: (Member) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf(memberToEdit?.name ?: "") }
    var phone by remember { mutableStateOf(memberToEdit?.phone ?: "") }
    var weight by remember { mutableStateOf(memberToEdit?.currentWeight?.toString() ?: "") }
    var birthday by remember { mutableStateOf(memberToEdit?.birthday) }
    var expanded by remember { mutableStateOf(false) }
    var selectedSchedule by remember { mutableStateOf(memberToEdit?.paymentSchedule ?: PaymentSchedule.MONTHLY) }
    var receiveSummaries by remember { mutableStateOf(memberToEdit?.receiveSummaries ?: true) }

    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = if (memberToEdit == null) "Add New Member" else "Edit Member",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number (WhatsApp)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it },
            label = { Text("Current Weight (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )

        // Simple Birthday Input (Text for now, DatePicker in full implementation)
        OutlinedTextField(
            value = birthday?.let { dateFormat.format(it) } ?: "",
            onValueChange = { /* Handle date selection */ },
            label = { Text("Birthday (Optional)") },
            readOnly = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            trailingIcon = {
                IconButton(onClick = { /* Open DatePicker */ }) {
                    Icon(androidx.compose.material.icons.Icons.Default.DateRange, contentDescription = null)
                }
            }
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            OutlinedTextField(
                value = selectedSchedule.name,
                onValueChange = {},
                readOnly = true,
                label = { Text("Payment Schedule") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                PaymentSchedule.values().forEach { schedule ->
                    DropdownMenuItem(
                        text = { Text(schedule.name) },
                        onClick = {
                            selectedSchedule = schedule
                            expanded = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "WhatsApp Summaries", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = "Send weekly workout reports",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            Switch(
                checked = receiveSummaries,
                onCheckedChange = { receiveSummaries = it }
            )
        }

        Button(
            onClick = {
                val savedMember = memberToEdit?.copy(
                    name = name,
                    phone = phone,
                    birthday = birthday,
                    paymentSchedule = selectedSchedule,
                    currentWeight = weight.toFloatOrNull() ?: 0f,
                    receiveSummaries = receiveSummaries
                ) ?: Member(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    phone = phone,
                    birthday = birthday,
                    paymentSchedule = selectedSchedule,
                    currentWeight = weight.toFloatOrNull() ?: 0f,
                    joinDate = Date(),
                    lastPaymentDate = Date(),
                    receiveSummaries = receiveSummaries
                )
                onMemberSaved(savedMember)
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = name.isNotBlank() && phone.isNotBlank()
        ) {
            Text(if (memberToEdit == null) "Save Member" else "Update Member")
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("Cancel")
        }
    }
}
