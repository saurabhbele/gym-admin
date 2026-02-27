package com.example.gymapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gymapp.models.Member

@Composable
fun WeightTrackerScreen(
    members: List<Member>,
    onWeightUpdated: (Member, Float) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredMembers = members.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Weekly Weight Tracker",
                style = MaterialTheme.typography.headlineSmall
            )
            TextButton(onClick = onBack) {
                Text("Back")
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search Member") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
        )

        LazyColumn {
            items(filteredMembers) { member ->
                WeightUpdateItem(member = member, onWeightUpdated = { weight ->
                    onWeightUpdated(member, weight)
                })
            }
        }
    }
}

@Composable
fun WeightUpdateItem(member: Member, onWeightUpdated: (Float) -> Unit) {
    var weightInput by remember { mutableStateOf(member.currentWeight.toString()) }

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
                Text(text = "Last: ${member.currentWeight} kg", style = MaterialTheme.typography.bodySmall)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("kg") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.width(80.dp).padding(end = 8.dp)
                )
                Button(
                    onClick = {
                        weightInput.toFloatOrNull()?.let { onWeightUpdated(it) }
                    },
                    enabled = weightInput.isNotBlank() && weightInput.toFloatOrNull() != null
                ) {
                    Text("Update")
                }
            }
        }
    }
}
