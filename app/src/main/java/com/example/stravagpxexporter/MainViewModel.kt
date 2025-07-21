package com.example.stravagpxexporter

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState
    
    private val stravaService = StravaGpxService()
    var currentGpxFile: File? = null
        private set
    
    fun downloadGpx(url: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            
            try {
                val routeId = extractRouteId(url)
                if (routeId == null) {
                    _uiState.value = UiState.Error("Invalid Strava URL. Please enter a valid route URL.")
                    return@launch
                }
                
                val file = stravaService.downloadGpxFile(getApplication(), routeId)
                currentGpxFile = file
                _uiState.value = UiState.Success
                
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error: ${e.message}")
            }
        }
    }
    
    private fun extractRouteId(url: String): String? {
        return try {
            val regex = Regex("strava\\.com/routes/([0-9]+)")
            regex.find(url)?.groupValues?.get(1)
        } catch (e: Exception) {
            null
        }
    }
}