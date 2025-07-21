package com.example.stravagpxexporter

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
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
    }
    
    private fun setupUI() {
        binding.downloadButton.setOnClickListener {
            val url = binding.urlInput.text.toString().trim()
            if (url.isNotEmpty()) {
                viewModel.downloadGpx(url)
            } else {
                binding.statusText.text = getString(R.string.invalid_url)
                binding.statusText.visibility = View.VISIBLE
            }
        }
        
        binding.openFileButton.setOnClickListener {
            viewModel.currentGpxFile?.let { file ->
                openFileWithExternalApp(file)
            }
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                updateUI(state)
            }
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