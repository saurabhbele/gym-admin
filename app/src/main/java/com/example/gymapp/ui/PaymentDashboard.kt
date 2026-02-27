package com.example.gymapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.gymapp.models.Member
import com.example.gymapp.utils.WhatsAppUtils
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PaymentDashboard(
    members: List<Member>,
    onPaymentReceived: (Member) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val dueMembers = members.filter { it.isPaymentDue() }
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Payment Dashboard",
                style = MaterialTheme.typography.headlineSmall
            )
            TextButton(onClick = onBack) {
                Text("Back")
            }
        }

        Text(
            text = "Due or Overdue: ${dueMembers.size}",
            style = MaterialTheme.typography.bodyLarge,
            color = if (dueMembers.isNotEmpty()) Color.Red else Color.Black,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        LazyColumn {
            items(dueMembers) { member ->
                PaymentDueItem(
                    member = member,
                    dueDate = dateFormat.format(member.getNextPaymentDate()),
                    onPaymentReceived = { onPaymentReceived(member) },
                    onSendReminder = {
                        val message = "Hi ${member.name}, your gym fee was due on ${dateFormat.format(member.getNextPaymentDate())}. Please clear it at your earliest convenience."
                        WhatsAppUtils.sendMessage(context, member.phone, message)
                    }
                )
            }
        }
    }
}

@Composable
fun PaymentDueItem(
    member: Member,
    dueDate: String,
    onPaymentReceived: () -> Unit,
    onSendReminder: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = member.name, style = MaterialTheme.typography.titleMedium)
                    Text(text = "Due: $dueDate", style = MaterialTheme.typography.bodySmall)
                }
                Button(onClick = onPaymentReceived) {
                    Text("Paid")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onSendReminder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Send WhatsApp Reminder")
            }
        }
    }
}
