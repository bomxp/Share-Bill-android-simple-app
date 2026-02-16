package com.example.myapplication.ui.dashboard

import android.content.res.Configuration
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.model.Group
import com.example.myapplication.split.formatVnd
import com.example.myapplication.ui.theme.MyApplicationTheme

@Composable
fun DashboardRoute(
    onGroupClick: (Long) -> Unit,
    onCreateGroup: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val needsProfile = viewModel.needsProfile()

    var showProfileDialog by remember { mutableStateOf(false) }

    LaunchedEffect(needsProfile) {
        if (needsProfile) {
            showProfileDialog = true
        }
    }

    if (showProfileDialog && needsProfile) {
        ProfileSetupDialog(
            onConfirm = { name ->
                viewModel.createProfile(name)
                showProfileDialog = false
            },
        )
    }

    DashboardScreen(
        uiState = uiState,
        onGroupClick = onGroupClick,
        onCreateGroup = onCreateGroup,
        onDeleteGroup = { viewModel.deleteGroup(it) },
    )
}

@Composable
fun ProfileSetupDialog(onConfirm: (String) -> Unit) {
    var name by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { /* non-dismissable */ },
        title = { Text("Welcome to BillSplit") },
        text = {
            Column {
                Text("Enter your name to get started:")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.trim().isNotEmpty()) onConfirm(name.trim()) },
                enabled = name.trim().isNotEmpty(),
            ) {
                Text("Continue")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onGroupClick: (Long) -> Unit,
    onCreateGroup: () -> Unit,
    onDeleteGroup: (Long) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("BillSplit") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateGroup) {
                Icon(Icons.Default.Add, contentDescription = "Create Group")
            }
        },
    ) { padding ->
        when (uiState) {
            is DashboardUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            is DashboardUiState.Success -> {
                if (uiState.groups.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Group,
                                contentDescription = null,
                                modifier = Modifier.padding(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "No groups yet.\nTap + to create one!",
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = padding,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item {
                            TotalBalanceCard(
                                totalOutstanding = uiState.totalOutstanding,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                        items(uiState.groups, key = { it.group.id }) { summary ->
                            GroupCard(
                                summary = summary,
                                onClick = { onGroupClick(summary.group.id) },
                                onDelete = { onDeleteGroup(summary.group.id) },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TotalBalanceCard(totalOutstanding: Long, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Total Outstanding",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
                text = formatVnd(totalOutstanding),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
fun GroupCard(
    summary: GroupSummary,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete Group") },
            text = { Text("Delete \"${summary.group.name}\" and all its expenses?") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete()
                    showDeleteConfirmation = false
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.group.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${summary.memberCount} members",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = { showDeleteConfirmation = true }) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete group",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

// --- Previews ---

private val mockGroups = listOf(
    GroupSummary(group = Group(1, "Team Lunch Q1", 0L), memberCount = 5, outstandingBalance = 250_000),
    GroupSummary(group = Group(2, "Da Nang Trip", 0L), memberCount = 8, outstandingBalance = 1_500_000),
    GroupSummary(group = Group(3, "Shared Utilities", 0L), memberCount = 3, outstandingBalance = 0),
)

@Preview(showBackground = true, name = "Dashboard - Light")
@Composable
private fun DashboardScreenPreviewLight() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        DashboardScreen(
            uiState = DashboardUiState.Success(
                groups = mockGroups,
                totalOutstanding = 1_750_000,
                hasProfile = true,
            ),
            onGroupClick = {},
            onCreateGroup = {},
            onDeleteGroup = {},
        )
    }
}

@Preview(showBackground = true, name = "Dashboard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DashboardScreenPreviewDark() {
    MyApplicationTheme(darkTheme = true, dynamicColor = false) {
        DashboardScreen(
            uiState = DashboardUiState.Success(
                groups = mockGroups,
                totalOutstanding = 1_750_000,
                hasProfile = true,
            ),
            onGroupClick = {},
            onCreateGroup = {},
            onDeleteGroup = {},
        )
    }
}

@Preview(showBackground = true, name = "Dashboard - FontScale 1.5", fontScale = 1.5f)
@Composable
private fun DashboardScreenPreviewLargeFont() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        DashboardScreen(
            uiState = DashboardUiState.Success(
                groups = mockGroups,
                totalOutstanding = 1_750_000,
                hasProfile = true,
            ),
            onGroupClick = {},
            onCreateGroup = {},
            onDeleteGroup = {},
        )
    }
}

@Preview(showBackground = true, name = "Dashboard - Empty")
@Composable
private fun DashboardScreenPreviewEmpty() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        DashboardScreen(
            uiState = DashboardUiState.Success(
                groups = emptyList(),
                totalOutstanding = 0,
                hasProfile = true,
            ),
            onGroupClick = {},
            onCreateGroup = {},
            onDeleteGroup = {},
        )
    }
}
