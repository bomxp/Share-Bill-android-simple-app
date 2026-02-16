package com.example.myapplication.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.ExpenseRepository
import com.example.myapplication.data.repository.GroupRepository
import com.example.myapplication.model.Group
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GroupSummary(
    val group: Group,
    val memberCount: Int = 0,
    val outstandingBalance: Long = 0L,
)

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(
        val groups: List<GroupSummary>,
        val totalOutstanding: Long,
        val hasProfile: Boolean,
    ) : DashboardUiState
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val groupRepository: GroupRepository,
) : ViewModel() {

    private val _needsProfile = MutableStateFlow(false)

    val uiState: StateFlow<DashboardUiState> = groupRepository.getAllGroups()
        .map { groups ->
            val summaries = groups.map { group ->
                GroupSummary(
                    group = group,
                    memberCount = groupRepository.getMemberCount(group.id),
                    outstandingBalance = 0L,
                )
            }
            DashboardUiState.Success(
                groups = summaries,
                totalOutstanding = summaries.sumOf { it.outstandingBalance },
                hasProfile = !_needsProfile.value,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardUiState.Loading,
        )

    init {
        viewModelScope.launch {
            _needsProfile.value = !groupRepository.hasAnyUser()
        }
    }

    fun checkProfile() {
        viewModelScope.launch {
            _needsProfile.value = !groupRepository.hasAnyUser()
        }
    }

    fun needsProfile(): Boolean = _needsProfile.value

    fun createProfile(name: String) {
        viewModelScope.launch {
            groupRepository.createSelfUser(name)
            _needsProfile.value = false
        }
    }

    fun deleteGroup(groupId: Long) {
        viewModelScope.launch {
            groupRepository.deleteGroup(groupId)
        }
    }
}
