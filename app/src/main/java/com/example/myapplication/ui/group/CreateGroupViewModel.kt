package com.example.myapplication.ui.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.GroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateGroupUiState(
    val groupName: String = "",
    val memberNames: List<String> = emptyList(),
    val newMemberName: String = "",
    val error: String? = null,
    val createdGroupId: Long? = null,
)

@HiltViewModel
class CreateGroupViewModel @Inject constructor(
    private val groupRepository: GroupRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateGroupUiState())
    val uiState: StateFlow<CreateGroupUiState> = _uiState.asStateFlow()

    fun updateGroupName(name: String) {
        _uiState.value = _uiState.value.copy(groupName = name, error = null)
    }

    fun updateNewMemberName(name: String) {
        _uiState.value = _uiState.value.copy(newMemberName = name, error = null)
    }

    fun addMember() {
        val state = _uiState.value
        val name = state.newMemberName.trim()
        if (name.isEmpty()) {
            _uiState.value = state.copy(error = "Member name cannot be empty")
            return
        }
        if (name.length > 50) {
            _uiState.value = state.copy(error = "Member name must be at most 50 characters")
            return
        }
        if (state.memberNames.any { it.equals(name, ignoreCase = true) }) {
            _uiState.value = state.copy(error = "Duplicate member name")
            return
        }
        _uiState.value = state.copy(
            memberNames = state.memberNames + name,
            newMemberName = "",
            error = null,
        )
    }

    fun removeMember(index: Int) {
        val state = _uiState.value
        _uiState.value = state.copy(
            memberNames = state.memberNames.toMutableList().apply { removeAt(index) },
            error = null,
        )
    }

    fun createGroup() {
        val state = _uiState.value
        val groupName = state.groupName.trim()
        if (groupName.isEmpty()) {
            _uiState.value = state.copy(error = "Group name is required")
            return
        }
        if (groupName.length > 100) {
            _uiState.value = state.copy(error = "Group name must be at most 100 characters")
            return
        }
        if (state.memberNames.size < 2) {
            _uiState.value = state.copy(error = "At least 2 members are required")
            return
        }

        viewModelScope.launch {
            val groupId = groupRepository.createGroup(groupName, state.memberNames)
            _uiState.value = state.copy(createdGroupId = groupId)
        }
    }
}
