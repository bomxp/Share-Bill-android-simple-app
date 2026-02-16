package com.example.myapplication.ui.screens

import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.ocr.OcrManager
import com.example.myapplication.ocr.ParsedBillHolder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BillCaptureUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val navigateToReview: Boolean = false,
)

@HiltViewModel
class BillCaptureViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val groupId: Long = savedStateHandle.get<Long>("groupId") ?: 0L

    private val ocrManager = OcrManager()

    private val _uiState = MutableStateFlow(BillCaptureUiState())
    val uiState: StateFlow<BillCaptureUiState> = _uiState.asStateFlow()

    fun processImage(bitmap: Bitmap, imageUri: String = "") {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            val result = ocrManager.recognizeAndParse(bitmap, imageUri)
            ParsedBillHolder.parsedBill = result
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                navigateToReview = true,
            )
        }
    }

    fun onNavigated() {
        _uiState.value = _uiState.value.copy(navigateToReview = false)
    }
}
