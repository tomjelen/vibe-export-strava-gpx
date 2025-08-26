package com.example.stravagpxexporter

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.TimeUnit

class StravaAuthService(private val context: Context) {
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
    
    private val tokenStorage = TokenStorage(context)
    
    // App developer's Strava API credentials from build configuration
    private val clientId = BuildConfig.STRAVA_CLIENT_ID
    private val clientSecret = BuildConfig.STRAVA_CLIENT_SECRET
    private val redirectUri = BuildConfig.STRAVA_REDIRECT_URI
    
    // PKCE parameters
    private var codeVerifier: String? = null
    
    fun isAuthenticated(): Boolean {
        return tokenStorage.isTokenValid()
    }
    
    fun getAuthorizationUrl(): String {
        // Generate PKCE code verifier and challenge
        codeVerifier = generateCodeVerifier()
        val codeChallenge = generateCodeChallenge(codeVerifier!!)
        
        return Uri.Builder()
            .scheme("https")
            .authority("www.strava.com")
            .path("/oauth/mobile/authorize")
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", redirectUri)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("scope", "read,activity:read")
            .appendQueryParameter("code_challenge", codeChallenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .build()
            .toString()
    }
    
    suspend fun exchangeCodeForToken(authorizationCode: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val requestBody = FormBody.Builder()
                .add("client_id", clientId)
                .add("client_secret", clientSecret)
                .add("code", authorizationCode)
                .add("code_verifier", codeVerifier ?: "")
                .add("grant_type", "authorization_code")
                .build()
            
            val request = Request.Builder()
                .url("https://www.strava.com/oauth/token")
                .post(requestBody)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build()
            
            val response = client.newCall(request).execute()
            
            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "No error body"
                throw IOException("Token exchange failed: HTTP ${response.code} - $errorBody")
            }
            
            val responseBody = response.body?.string() ?: throw IOException("Empty response")
            val jsonResponse = JSONObject(responseBody)
            
            val accessToken = jsonResponse.getString("access_token")
            val refreshToken = jsonResponse.getString("refresh_token")
            val expiresAt = jsonResponse.getLong("expires_at")
            
            tokenStorage.saveTokens(accessToken, refreshToken, expiresAt)
            
            return@withContext true
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext false
        }
    }
    
    suspend fun refreshAccessToken(): Boolean = withContext(Dispatchers.IO) {
        try {
            val refreshToken = tokenStorage.getRefreshToken() ?: return@withContext false
            
            val requestBody = FormBody.Builder()
                .add("client_id", clientId)
                .add("client_secret", clientSecret)
                .add("refresh_token", refreshToken)
                .add("grant_type", "refresh_token")
                .build()
            
            val request = Request.Builder()
                .url("https://www.strava.com/oauth/token")
                .post(requestBody)
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .build()
            
            val response = client.newCall(request).execute()
            
            if (!response.isSuccessful) {
                // Refresh failed, user needs to re-authenticate
                tokenStorage.clearTokens()
                return@withContext false
            }
            
            val responseBody = response.body?.string() ?: throw IOException("Empty response")
            val jsonResponse = JSONObject(responseBody)
            
            val accessToken = jsonResponse.getString("access_token")
            val newRefreshToken = jsonResponse.getString("refresh_token")
            val expiresAt = jsonResponse.getLong("expires_at")
            
            tokenStorage.saveTokens(accessToken, newRefreshToken, expiresAt)
            
            return@withContext true
        } catch (e: Exception) {
            e.printStackTrace()
            tokenStorage.clearTokens()
            return@withContext false
        }
    }
    
    fun getAccessToken(): String? {
        return tokenStorage.getAccessToken()
    }
    
    fun logout() {
        tokenStorage.clearTokens()
    }
    
    private fun generateCodeVerifier(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }
    
    private fun generateCodeChallenge(codeVerifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(codeVerifier.toByteArray())
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hash)
    }
}