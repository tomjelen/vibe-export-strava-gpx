package com.example.stravagpxexporter

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState
    
    private val _authState = MutableStateFlow(false)
    val authState: StateFlow<Boolean> = _authState
    
    private val stravaService = StravaGpxService(getApplication())
    private val authService = StravaAuthService(getApplication())
    var currentGpxFile: File? = null
        private set
    
    init {
        checkAuthenticationStatus()
    }
    
    fun downloadGpx(url: String) {
        viewModelScope.launch {
            if (!stravaService.isAuthenticated()) {
                _uiState.value = UiState.Error("Please connect to Strava first")
                return@launch
            }
            
            _uiState.value = UiState.Loading
            
            try {
                val routeId = extractRouteId(url)
                if (routeId == null) {
                    _uiState.value = UiState.Error("Invalid Strava URL. Please enter a valid route or event URL.")
                    return@launch
                }
                
                val file = stravaService.downloadGpxFile(routeId)
                currentGpxFile = file
                _uiState.value = UiState.Success
                
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Error: ${e.message}")
            }
        }
    }
    
    fun getAuthorizationUrl(): String {
        return authService.getAuthorizationUrl()
    }
    
    fun handleAuthorizationCode(code: String) {
        viewModelScope.launch {
            val success = authService.exchangeCodeForToken(code)
            if (success) {
                _authState.value = true
                _uiState.value = UiState.Idle
            } else {
                _uiState.value = UiState.Error("Authentication failed. Please try again.")
            }
        }
    }
    
    fun logout() {
        authService.logout()
        _authState.value = false
        currentGpxFile = null
        _uiState.value = UiState.Idle
    }
    
    private fun checkAuthenticationStatus() {
        _authState.value = stravaService.isAuthenticated()
    }
    
    private suspend fun extractRouteId(url: String): String? {
        return try {
            val finalUrl = if (url.contains("strava.app.link")) {
                resolveRedirectUrl(url) ?: return null
            } else {
                url
            }

            // Check for direct route URL
            val routeRegex = Regex("strava\\.com/routes/([0-9]+)")
            routeRegex.find(finalUrl)?.groupValues?.get(1)?.let { return it }

            // Check for group event URL and extract route from event
            val eventRegex = Regex("strava\\.com/clubs/([0-9]+)/group_events/([0-9]+)")
            val eventMatch = eventRegex.find(finalUrl)
            if (eventMatch != null) {
                val clubId = eventMatch.groupValues[1]
                val eventId = eventMatch.groupValues[2]
                return extractRouteFromEvent(clubId, eventId)
            }

            null
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun extractRouteFromEvent(clubId: String, eventId: String): String? {
        return stravaService.getRouteFromGroupEvent(clubId, eventId)
    }

    private suspend fun resolveRedirectUrl(url: String): String? = withContext(Dispatchers.IO) {
        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.instanceFollowRedirects = false
            connection.requestMethod = "HEAD"
            connection.connect()

            val responseCode = connection.responseCode
            if (responseCode in 300..399) {
                val locationHeader = connection.getHeaderField("Location")
                connection.disconnect()
                locationHeader
            } else {
                connection.disconnect()
                url
            }
        } catch (e: Exception) {
            null
        }
    }
}