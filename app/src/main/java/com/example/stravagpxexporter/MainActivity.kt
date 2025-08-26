package com.example.stravagpxexporter

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.stravagpxexporter.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        observeViewModel()
        
        // Handle OAuth redirect if this activity was started by one
        handleIntent(intent)
    }
    
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }
    
    private fun handleIntent(intent: Intent) {
        if (intent.action == Intent.ACTION_VIEW) {
            val uri = intent.data
            if (uri != null) {
                // Handle custom scheme redirect
                val isValidRedirect = uri.scheme == "stravaexporter" && uri.host == "stravaexporter"
                
                if (isValidRedirect) {
                    val code = uri.getQueryParameter("code")
                    val error = uri.getQueryParameter("error")
                    
                    if (error != null) {
                        binding.statusText.text = "Authentication cancelled or failed"
                        binding.statusText.visibility = View.VISIBLE
                    } else if (code != null) {
                        viewModel.handleAuthorizationCode(code)
                    }
                }
            }
        }
    }
    
    private fun setupUI() {
        binding.connectButton.setOnClickListener {
            startStravaAuthentication()
        }
        
        
        binding.downloadButton.setOnClickListener {
            val url = binding.urlInput.text.toString().trim()
            if (url.isNotEmpty()) {
                viewModel.downloadGpx(url)
            } else {
                binding.statusText.text = "Please enter a valid Strava route URL"
                binding.statusText.visibility = View.VISIBLE
            }
        }
        
        binding.openFileButton.setOnClickListener {
            viewModel.currentGpxFile?.let { file ->
                openFileWithExternalApp(file)
            }
        }
    }
    
    private fun startStravaAuthentication() {
        val authUrl = viewModel.getAuthorizationUrl()
        
        if (BuildConfig.STRAVA_CLIENT_ID == "YOUR_STRAVA_CLIENT_ID") {
            binding.statusText.text = "This app hasn't been configured with Strava API credentials yet. Please contact the developer."
            binding.statusText.visibility = View.VISIBLE
            return
        }
        
        val customTabsIntent = CustomTabsIntent.Builder().build()
        customTabsIntent.launchUrl(this, Uri.parse(authUrl))
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                updateUI(state)
            }
        }
        
        lifecycleScope.launch {
            viewModel.authState.collect { isAuthenticated ->
                updateAuthUI(isAuthenticated)
            }
        }
    }
    
    private fun updateAuthUI(isAuthenticated: Boolean) {
        if (isAuthenticated) {
            binding.connectButton.visibility = View.GONE
            binding.authStatusText.visibility = View.VISIBLE
            binding.authStatusText.text = "✓ Connected to Strava"
            binding.urlInputLayout.visibility = View.VISIBLE
            binding.downloadButton.visibility = View.VISIBLE
        } else {
            binding.connectButton.visibility = View.VISIBLE
            binding.authStatusText.visibility = View.GONE
            binding.urlInputLayout.visibility = View.GONE
            binding.downloadButton.visibility = View.GONE
        }
    }
    
    private fun updateUI(state: UiState) {
        when (state) {
            is UiState.Idle -> {
                binding.progressIndicator.visibility = View.GONE
                binding.statusText.visibility = View.GONE
                binding.openFileButton.visibility = View.GONE
                binding.downloadButton.isEnabled = true
            }
            is UiState.Loading -> {
                binding.progressIndicator.visibility = View.VISIBLE
                binding.statusText.text = getString(R.string.downloading)
                binding.statusText.visibility = View.VISIBLE
                binding.openFileButton.visibility = View.GONE
                binding.downloadButton.isEnabled = false
            }
            is UiState.Success -> {
                binding.progressIndicator.visibility = View.GONE
                binding.statusText.text = getString(R.string.download_complete)
                binding.statusText.visibility = View.VISIBLE
                binding.openFileButton.visibility = View.VISIBLE
                binding.downloadButton.isEnabled = true
            }
            is UiState.Error -> {
                binding.progressIndicator.visibility = View.GONE
                binding.statusText.text = state.message
                binding.statusText.visibility = View.VISIBLE
                binding.openFileButton.visibility = View.GONE
                binding.downloadButton.isEnabled = true
            }
        }
    }
    
    private fun openFileWithExternalApp(file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                file
            )
            
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/gpx+xml")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            val chooser = Intent.createChooser(intent, "Open GPX file with...")
            startActivity(chooser)
        } catch (e: Exception) {
            binding.statusText.text = "Error opening file: ${e.message}"
            binding.statusText.visibility = View.VISIBLE
        }
    }
}