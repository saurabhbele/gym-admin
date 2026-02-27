package com.example.gymapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.gymapp.models.Member

enum class Screen {
    DASHBOARD, ATTENDANCE, ADD_MEMBER, WORKOUT_LOG, WEIGHT_TRACKER, PAYMENTS, SETTINGS, MANAGE_MEMBERS, EDIT_MEMBER, WEEKLY_SUMMARY, ANALYTICS, MEMBER_DETAIL
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    var currentScreen by remember { mutableStateOf(Screen.DASHBOARD) }
    var selectedMember by remember { mutableStateOf<Member?>(null) }

    // Mock data for demonstration
    val members = remember { mutableStateListOf<Member>() }
    val activeMembers = members.filter { !it.isArchived }
    val birthdayMembers = activeMembers.filter { it.isBirthdayToday() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gym Admin Pro") },
                actions = {
                    IconButton(onClick = { currentScreen = Screen.SETTINGS }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (currentScreen) {
                Screen.DASHBOARD -> Column {
                    if (birthdayMembers.isNotEmpty()) {
                        BirthdayAlert(birthdayMembers)
                    }
                    DashboardGrid(onNavigate = { currentScreen = it })
                }
                Screen.ATTENDANCE -> AttendanceScreen(
                    members = activeMembers,
                    onCheckIn = { member ->
                        selectedMember = member
                        currentScreen = Screen.WORKOUT_LOG
                    }
                )
                Screen.ADD_MEMBER -> AddMemberScreen(
                    onMemberSaved = {
                        members.add(it)
                        currentScreen = Screen.DASHBOARD
                    },
                    onBack = { currentScreen = Screen.DASHBOARD }
                )
                Screen.EDIT_MEMBER -> selectedMember?.let { member ->
                    AddMemberScreen(
                        memberToEdit = member,
                        onMemberSaved = { updatedMember ->
                            val index = members.indexOfFirst { it.id == updatedMember.id }
                            if (index != -1) {
                                members[index] = updatedMember
                            }
                            currentScreen = Screen.MANAGE_MEMBERS
                        },
                        onBack = { currentScreen = Screen.MANAGE_MEMBERS }
                    )
                }
                Screen.WORKOUT_LOG -> selectedMember?.let { member ->
                    WorkoutSelectionScreen(
                        member = member,
                        onExerciseSelected = { exercise ->
                            currentScreen = Screen.DASHBOARD
                        },
                        onBack = { currentScreen = Screen.ATTENDANCE }
                    )
                }
                Screen.WEIGHT_TRACKER -> WeightTrackerScreen(
                    members = activeMembers,
                    onWeightUpdated = { member, weight ->
                        val index = members.indexOfFirst { it.id == member.id }
                        if (index != -1) {
                            members[index] = member.copy(currentWeight = weight)
                        }
                    },
                    onBack = { currentScreen = Screen.DASHBOARD }
                )
                Screen.PAYMENTS -> PaymentDashboard(
                    members = activeMembers,
                    onPaymentReceived = { member ->
                        val index = members.indexOfFirst { it.id == member.id }
                        if (index != -1) {
                            members[index] = member.copy(lastPaymentDate = java.util.Date())
                        }
                        currentScreen = Screen.DASHBOARD
                    },
                    onBack = { currentScreen = Screen.DASHBOARD }
                )
                Screen.SETTINGS -> SettingsScreen(
                    members = members,
                    onBack = { currentScreen = Screen.DASHBOARD }
                )
                Screen.MANAGE_MEMBERS -> MemberManagementScreen(
                    members = members,
                    onEditMember = { member ->
                        selectedMember = member
                        currentScreen = Screen.EDIT_MEMBER
                    },
                    onArchiveMember = { member ->
                        val index = members.indexOfFirst { it.id == member.id }
                        if (index != -1) {
                            members[index] = member.copy(isArchived = !member.isArchived)
                        }
                    },
                    onDeleteMember = { member ->
                        members.remove(member)
                    },
                    onBack = { currentScreen = Screen.DASHBOARD }
                )
                Screen.WEEKLY_SUMMARY -> WeeklySummaryScreen(
                    members = activeMembers,
                    onBack = { currentScreen = Screen.DASHBOARD }
                )
                Screen.ANALYTICS -> AnalyticsScreen(
                    members = members,
                    onBack = { currentScreen = Screen.DASHBOARD }
                )
                Screen.MEMBER_DETAIL -> selectedMember?.let { member ->
                    MemberDetailScreen(
                        member = member,
                        weightLogs = emptyList(), // Fetch from DB in real app
                        onBack = { currentScreen = Screen.MANAGE_MEMBERS }
                    )
                }
            }
        }
    }
}

@Composable
fun BirthdayAlert(birthdayMembers: List<Member>) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFBC02D))
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Birthday Today: ${birthdayMembers.joinToString { it.name }}! 🎂",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun DashboardGrid(onNavigate: (Screen) -> Unit) {
    val menuItems = listOf(
        MenuItem("Attendance", Icons.Default.CheckCircle, Screen.ATTENDANCE),
        MenuItem("Add Member", Icons.Default.Add, Screen.ADD_MEMBER),
        MenuItem("Manage Members", Icons.Default.Person, Screen.MANAGE_MEMBERS),
        MenuItem("Weight Tracker", Icons.Default.Info, Screen.WEIGHT_TRACKER),
        MenuItem("Payments", Icons.Default.AccountBox, Screen.PAYMENTS),
        MenuItem("Weekly Summary", Icons.Default.Email, Screen.WEEKLY_SUMMARY),
        MenuItem("Analytics", Icons.Default.List, Screen.ANALYTICS)
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Welcome, Admin",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(menuItems) { item ->
                DashboardCard(item, onNavigate)
            }
        }
    }
}

data class MenuItem(val title: String, val icon: ImageVector, val screen: Screen)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardCard(item: MenuItem, onNavigate: (Screen) -> Unit) {
    Card(
        onClick = { onNavigate(item.screen) },
        modifier = Modifier.height(140.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}
