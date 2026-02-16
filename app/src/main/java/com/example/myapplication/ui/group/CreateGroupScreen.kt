package com.example.myapplication.ui.group

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.myapplication.ui.theme.MyApplicationTheme

@Composable
fun CreateGroupRoute(
    onGroupCreated: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: CreateGroupViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.createdGroupId) {
        uiState.createdGroupId?.let { onGroupCreated(it) }
    }

    CreateGroupScreen(
        uiState = uiState,
        onGroupNameChange = viewModel::updateGroupName,
        onMemberNameChange = viewModel::updateNewMemberName,
        onAddMember = viewModel::addMember,
        onRemoveMember = viewModel::removeMember,
        onCreateGroup = viewModel::createGroup,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    uiState: CreateGroupUiState,
    onGroupNameChange: (String) -> Unit,
    onMemberNameChange: (String) -> Unit,
    onAddMember: () -> Unit,
    onRemoveMember: (Int) -> Unit,
    onCreateGroup: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Group") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            OutlinedTextField(
                value = uiState.groupName,
                onValueChange = onGroupNameChange,
                label = { Text("Group Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Members (${uiState.memberNames.size})",
                style = MaterialTheme.typography.titleSmall,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = uiState.newMemberName,
                    onValueChange = onMemberNameChange,
                    label = { Text("Member name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onAddMember) {
                    Icon(Icons.Default.Add, contentDescription = "Add member")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                itemsIndexed(uiState.memberNames) { index, name ->
                    InputChip(
                        selected = false,
                        onClick = { },
                        label = { Text(name) },
                        trailingIcon = {
                            IconButton(onClick = { onRemoveMember(index) }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove $name",
                                )
                            }
                        },
                    )
                }
            }

            uiState.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onCreateGroup,
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.groupName.isNotBlank() && uiState.memberNames.size >= 2,
            ) {
                Text("Create Group")
            }
        }
    }
}

// --- Previews ---

@Preview(showBackground = true, name = "CreateGroup - Light")
@Composable
private fun CreateGroupScreenPreviewLight() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        CreateGroupScreen(
            uiState = CreateGroupUiState(
                groupName = "Team Lunch",
                memberNames = listOf("Linh", "Minh", "Hoa"),
                newMemberName = "Tung",
            ),
            onGroupNameChange = {},
            onMemberNameChange = {},
            onAddMember = {},
            onRemoveMember = {},
            onCreateGroup = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "CreateGroup - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CreateGroupScreenPreviewDark() {
    MyApplicationTheme(darkTheme = true, dynamicColor = false) {
        CreateGroupScreen(
            uiState = CreateGroupUiState(
                groupName = "Team Lunch",
                memberNames = listOf("Linh", "Minh", "Hoa"),
                newMemberName = "",
            ),
            onGroupNameChange = {},
            onMemberNameChange = {},
            onAddMember = {},
            onRemoveMember = {},
            onCreateGroup = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, name = "CreateGroup - FontScale 1.5", fontScale = 1.5f)
@Composable
private fun CreateGroupScreenPreviewLargeFont() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        CreateGroupScreen(
            uiState = CreateGroupUiState(
                groupName = "Team Lunch",
                memberNames = listOf("Linh", "Minh"),
                newMemberName = "",
                error = "At least 2 members are required",
            ),
            onGroupNameChange = {},
            onMemberNameChange = {},
            onAddMember = {},
            onRemoveMember = {},
            onCreateGroup = {},
            onBack = {},
        )
    }
}
