package com.example.stravagpxexporter

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class TokenStorage(private val context: Context) {
    
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("strava_tokens", Context.MODE_PRIVATE)
    private val keyAlias = "StravaTokenKey"
    
    init {
        generateKey()
    }
    
    private fun generateKey() {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)
        
        if (!keyStore.containsAlias(keyAlias)) {
            val keyGenerator = KeyGenerator.getInstance("AES", "AndroidKeyStore")
            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            
            keyGenerator.init(keyGenParameterSpec)
            keyGenerator.generateKey()
        }
    }
    
    private fun getKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)
        return keyStore.getKey(keyAlias, null) as SecretKey
    }
    
    private fun encrypt(data: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        
        val encryptedData = cipher.doFinal(data.toByteArray(Charsets.UTF_8))
        val iv = cipher.iv
        
        // Combine IV and encrypted data
        val combined = iv + encryptedData
        return Base64.encodeToString(combined, Base64.DEFAULT)
    }
    
    private fun decrypt(encryptedData: String): String {
        val combined = Base64.decode(encryptedData, Base64.DEFAULT)
        
        // Extract IV (first 12 bytes) and encrypted data
        val iv = combined.sliceArray(0..11)
        val encrypted = combined.sliceArray(12 until combined.size)
        
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val spec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.DECRYPT_MODE, getKey(), spec)
        
        val decryptedData = cipher.doFinal(encrypted)
        return String(decryptedData, Charsets.UTF_8)
    }
    
    fun saveTokens(accessToken: String, refreshToken: String, expiresAt: Long) {
        try {
            sharedPreferences.edit()
                .putString(KEY_ACCESS_TOKEN, encrypt(accessToken))
                .putString(KEY_REFRESH_TOKEN, encrypt(refreshToken))
                .putLong(KEY_EXPIRES_AT, expiresAt)
                .apply()
        } catch (e: Exception) {
            throw RuntimeException("Failed to save tokens", e)
        }
    }
    
    fun getAccessToken(): String? {
        return try {
            val encrypted = sharedPreferences.getString(KEY_ACCESS_TOKEN, null)
            if (encrypted != null) decrypt(encrypted) else null
        } catch (e: Exception) {
            null
        }
    }
    
    fun getRefreshToken(): String? {
        return try {
            val encrypted = sharedPreferences.getString(KEY_REFRESH_TOKEN, null)
            if (encrypted != null) decrypt(encrypted) else null
        } catch (e: Exception) {
            null
        }
    }
    
    fun getExpiresAt(): Long {
        return sharedPreferences.getLong(KEY_EXPIRES_AT, 0)
    }
    
    fun isTokenValid(): Boolean {
        val accessToken = getAccessToken()
        val expiresAt = getExpiresAt()
        return !accessToken.isNullOrEmpty() && System.currentTimeMillis() < expiresAt * 1000
    }
    
    fun clearTokens() {
        sharedPreferences.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_EXPIRES_AT)
            .apply()
    }
    
    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_EXPIRES_AT = "expires_at"
    }
}