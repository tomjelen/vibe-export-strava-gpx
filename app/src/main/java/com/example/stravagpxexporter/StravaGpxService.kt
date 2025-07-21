package com.example.stravagpxexporter

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class StravaGpxService {
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
    
    suspend fun downloadGpxFile(context: Context, routeId: String): File = withContext(Dispatchers.IO) {
        // Try the direct GPX export URL pattern that Strava uses
        val gpxUrl = "https://www.strava.com/routes/$routeId/export_gpx"
        
        val request = Request.Builder()
            .url(gpxUrl)
            .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36")
            .build()
        
        val response = client.newCall(request).execute()
        
        if (!response.isSuccessful) {
            throw IOException("Failed to download GPX file: HTTP ${response.code}")
        }
        
        val responseBody = response.body ?: throw IOException("Empty response body")
        val content = responseBody.string()
        
        // Check if we got a valid GPX file or an error page
        if (!content.contains("<?xml") || !content.contains("<gpx")) {
            throw IOException("Invalid GPX file received. The route might be private or require authentication.")
        }
        
        // Save file to app's private external files directory
        val downloadsDir = File(context.getExternalFilesDir(null), "downloads")
        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs()
        }
        
        val fileName = "strava_route_$routeId.gpx"
        val file = File(downloadsDir, fileName)
        
        file.writeText(content)
        
        return@withContext file
    }
}