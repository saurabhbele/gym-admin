package com.example.gymapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.gymapp.models.Member
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    members: List<Member>,
    onBack: () -> Unit
) {
    val totalMembers = members.size
    val activeMembers = members.count { !it.isPaymentDue() }
    val overdueMembers = totalMembers - activeMembers

    // Simple revenue estimation
    val estimatedMonthlyRevenue = members.sumOf {
        when (it.paymentSchedule) {
            com.example.gymapp.models.PaymentSchedule.MONTHLY -> 1000.0 // Example rates
            com.example.gymapp.models.PaymentSchedule.QUARTERLY -> 2500.0 / 3.0
            com.example.gymapp.models.PaymentSchedule.YEARLY -> 8000.0 / 12.0
        }
    }.toInt()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gym Analytics") },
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
                StatCard("Total Members", totalMembers.toString(), MaterialTheme.colorScheme.primaryContainer)
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatCard("Active", activeMembers.toString(), Color(0xFFC8E6C9), Modifier.weight(1f))
                    StatCard("Overdue", overdueMembers.toString(), Color(0xFFFFCDD2), Modifier.weight(1f))
                }
            }
            item {
                StatCard(
                    "Est. Monthly Revenue",
                    "₹$estimatedMonthlyRevenue",
                    MaterialTheme.colorScheme.secondaryContainer
                )
            }
            item {
                Text(
                    text = "Note: Revenue is estimated based on active payment schedules.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, containerColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelLarge)
            Text(text = value, style = MaterialTheme.typography.headlineLarge)
        }
    }
}
