package com.example.gymapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gymapp.models.Member
import com.example.gymapp.models.WeightLog
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberDetailScreen(
    member: Member,
    weightLogs: List<WeightLog>,
    onBack: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    // Calculate weight change
    val initialWeight = weightLogs.lastOrNull()?.weight ?: member.currentWeight
    val weightChange = member.currentWeight - initialWeight
    val changeColor = if (weightChange <= 0) Color(0xFF4CAF50) else Color.Red // Green for loss, Red for gain

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(member.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Weight Progress", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Current", style = MaterialTheme.typography.labelSmall)
                                Text(text = "${member.currentWeight} kg", style = MaterialTheme.typography.headlineMedium)
                            }
                            Column {
                                Text(text = "Change", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    text = "${if (weightChange > 0) "+" else ""}${String.format("%.1f", weightChange)} kg",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = changeColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(text = "Weight History", style = MaterialTheme.typography.titleMedium)
            }

            items(weightLogs) { log ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = dateFormat.format(log.date))
                    Text(text = "${log.weight} kg", fontWeight = FontWeight.Bold)
                }
                Divider()
            }
        }
    }
}
