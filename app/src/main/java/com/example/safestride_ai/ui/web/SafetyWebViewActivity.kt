package com.example.safestride_ai.ui.web

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.webkit.WebViewClient
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.safestride_ai.databinding.ActivitySafetyWebViewBinding
import com.example.safestride_ai.util.LocationHelper

class SafetyWebViewActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySafetyWebViewBinding

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                loadMap()
            } else {
                binding.webView.loadData("Location permission denied. Cannot display map.", "text/html", "UTF-8")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySafetyWebViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.webView.webViewClient = WebViewClient()
        binding.webView.settings.javaScriptEnabled = true

        checkLocationPermission()

        binding.backButton.setOnClickListener {
            finish()
        }
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                loadMap()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    private fun loadMap() {
        LocationHelper.fetchCurrentLocation(this) { locationString ->
            if (locationString.contains(",")) {
                val url = "https://www.google.com/maps?q=$locationString"
                binding.webView.loadUrl(url)
            } else {
                binding.webView.loadData(locationString, "text/html", "UTF-8")
            }
        }
    }
}
