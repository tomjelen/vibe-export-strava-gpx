package com.example.stravagpxexporter

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class StravaGpxService(private val context: Context) {
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
    
    private val authService = StravaAuthService(context)
    
    suspend fun downloadGpxFile(routeId: String): File = withContext(Dispatchers.IO) {
        // Check if we have a valid access token
        if (!authService.isAuthenticated()) {
            throw IOException("User not authenticated. Please connect to Strava first.")
        }
        
        var accessToken = authService.getAccessToken()
        
        // Try multiple GPX download approaches
        // Approach 1: Strava API v3 route export endpoint
        try {
            return@withContext downloadFromApiEndpoint(routeId, accessToken!!)
        } catch (e: IOException) {
            // If unauthorized, try to refresh token
            if (e.message?.contains("401") == true || e.message?.contains("unauthorized") == true) {
                if (authService.refreshAccessToken()) {
                    accessToken = authService.getAccessToken()
                    try {
                        return@withContext downloadFromApiEndpoint(routeId, accessToken!!)
                    } catch (refreshException: IOException) {
                        // Fall through to try web endpoint
                    }
                }
            }
        }
        
        // Approach 2: Direct web endpoint with authentication
        try {
            return@withContext downloadFromWebEndpoint(routeId, accessToken!!)
        } catch (e: IOException) {
            // If all approaches fail, throw this exception
            throw IOException("Failed to download GPX file from all available endpoints. Last error: ${e.message}", e)
        }
    }
    
    private suspend fun downloadFromApiEndpoint(routeId: String, accessToken: String): File {
        val apiUrl = "https://www.strava.com/api/v3/routes/$routeId/export_gpx"
        
        val request = Request.Builder()
            .url(apiUrl)
            .addHeader("Authorization", "Bearer $accessToken")
            .addHeader("Accept", "application/gpx+xml")
            .build()
        
        return executeDownload(request, routeId, "API")
    }
    
    private suspend fun downloadFromWebEndpoint(routeId: String, accessToken: String): File {
        val webUrl = "https://www.strava.com/routes/$routeId/export_gpx"
        
        val request = Request.Builder()
            .url(webUrl)
            .addHeader("Authorization", "Bearer $accessToken")
            .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 12; SM-G973F) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
            .addHeader("Accept", "application/gpx+xml, */*")
            .addHeader("Referer", "https://www.strava.com/routes/$routeId")
            .build()
        
        return executeDownload(request, routeId, "Web")
    }
    
    private suspend fun executeDownload(request: Request, routeId: String, source: String): File {
        val response = client.newCall(request).execute()
        
        when (response.code) {
            401 -> throw IOException("Unauthorized: Access token may be expired or invalid")
            403 -> throw IOException("Forbidden: You may not have permission to access this route")
            404 -> throw IOException("Route not found: Route ID $routeId does not exist or is not accessible")
            429 -> throw IOException("Rate limit exceeded: Please wait before trying again")
            in 500..599 -> throw IOException("Strava server error: Please try again later")
        }
        
        if (!response.isSuccessful) {
            throw IOException("$source endpoint failed: HTTP ${response.code}")
        }
        
        val responseBody = response.body ?: throw IOException("Empty response body from $source endpoint")
        val content = responseBody.string()
        
        // Check if we got a valid GPX file or an error page
        if (content.contains("<html") || content.contains("login") || content.contains("sign in")) {
            throw IOException("$source endpoint returned HTML instead of GPX. Authentication may have failed.")
        }
        
        if (!content.contains("<?xml") || !content.contains("<gpx")) {
            throw IOException("Invalid GPX file from $source endpoint. Got: ${content.take(100)}...")
        }
        
        // Save file to app's private external files directory
        val downloadsDir = File(context.getExternalFilesDir(null), "downloads")
        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs()
        }
        
        val fileName = "strava_route_$routeId.gpx"
        val file = File(downloadsDir, fileName)
        
        file.writeText(content)
        
        return file
    }
    
    suspend fun getRouteFromGroupEvent(clubId: String, eventId: String): String? = withContext(Dispatchers.IO) {
        if (!authService.isAuthenticated()) {
            return@withContext null
        }

        var accessToken = authService.getAccessToken()

        try {
            return@withContext getRouteFromEventWithToken(clubId, eventId, accessToken!!)
        } catch (e: IOException) {
            // If unauthorized, try to refresh token
            if (e.message?.contains("401") == true || e.message?.contains("unauthorized") == true) {
                if (authService.refreshAccessToken()) {
                    accessToken = authService.getAccessToken()
                    try {
                        return@withContext getRouteFromEventWithToken(clubId, eventId, accessToken!!)
                    } catch (refreshException: IOException) {
                        return@withContext null
                    }
                }
            }
            return@withContext null
        }
    }

    private suspend fun getRouteFromEventWithToken(clubId: String, eventId: String, accessToken: String): String? {
        // Get group events from club
        val apiUrl = "https://www.strava.com/api/v3/clubs/$clubId/group_events"

        val request = Request.Builder()
            .url(apiUrl)
            .addHeader("Authorization", "Bearer $accessToken")
            .addHeader("Accept", "application/json")
            .build()

        val response = client.newCall(request).execute()

        when (response.code) {
            401 -> throw IOException("Unauthorized: Access token may be expired or invalid")
            403 -> throw IOException("Forbidden: You may not have permission to access this club")
            404 -> throw IOException("Club not found: Club ID $clubId does not exist or is not accessible")
            429 -> throw IOException("Rate limit exceeded: Please wait before trying again")
            in 500..599 -> throw IOException("Strava server error: Please try again later")
        }

        if (!response.isSuccessful) {
            throw IOException("Group events API failed: HTTP ${response.code}")
        }

        val responseBody = response.body ?: throw IOException("Empty response from group events API")
        val jsonString = responseBody.string()

        try {
            val jsonArray = org.json.JSONArray(jsonString)

            // Find the specific event
            for (i in 0 until jsonArray.length()) {
                val event = jsonArray.getJSONObject(i)
                if (event.getString("id") == eventId) {
                    // Check if event has a route
                    if (event.has("route") && !event.isNull("route")) {
                        val route = event.getJSONObject("route")
                        return route.getString("id")
                    } else {
                        throw IOException("Group event does not have an associated route")
                    }
                }
            }

            throw IOException("Group event $eventId not found in club $clubId")

        } catch (e: org.json.JSONException) {
            throw IOException("Invalid JSON response from group events API: ${e.message}")
        }
    }

    fun isAuthenticated(): Boolean {
        return authService.isAuthenticated()
    }
}