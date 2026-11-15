package com.example.honbap.ui.placeDetail

import com.example.honbap.data.model.PlaceStats
import com.example.honbap.data.model.Review

sealed interface DetailUiState {
    object Loading : DetailUiState
    data class Error(val message: String) : DetailUiState
    data class Loaded(val stats: PlaceStats, val reviews: List<Review>) : DetailUiState
}