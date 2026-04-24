package com.example.safestride_ai.ui.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.safestride_ai.data.firebase.FirebaseAuthManager
import com.example.safestride_ai.databinding.ActivityDashboardBinding
import com.example.safestride_ai.sensor.SensorService
import com.example.safestride_ai.ui.ai.AiAssistantActivity
import com.example.safestride_ai.ui.emergency.EmergencyActivity
import com.example.safestride_ai.ui.web.SafetyWebViewActivity
import com.google.firebase.database.FirebaseDatabase

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            var allGranted = true
            for (isGranted in permissions.values) {
                if (!isGranted) {
                    allGranted = false
                    break
                }
            }

            if (allGranted) {
                startSensorService()
            } else {
                Toast.makeText(this, "Permissions are required for shake detection.", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.emergencyButton.setOnClickListener {
            startActivity(Intent(this, EmergencyActivity::class.java))
        }
        binding.safetyWebViewButton.setOnClickListener {
            startActivity(Intent(this, SafetyWebViewActivity::class.java))
        }

        binding.aiAssistantButton.setOnClickListener {
            startActivity(Intent(this, AiAssistantActivity::class.java))
        }

        loadUserName()
        checkPermissionsAndStartService()
    }

    private fun loadUserName() {
        val uid = FirebaseAuthManager.currentUserId(this)
        if (uid != null) {
            val database = FirebaseDatabase.getInstance().getReference("users").child(uid)
            database.child("name").get().addOnSuccessListener { snapshot ->
                val name = snapshot.value as? String
                if (!name.isNullOrBlank()) {
                    binding.tvWelcomeUser.text = "Welcome, $name"
                }
            }.addOnFailureListener {
                // Ignore error, keep default
            }
        }
    }

    private fun checkPermissionsAndStartService() {
        val permissionsToRequest = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.FOREGROUND_SERVICE) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.FOREGROUND_SERVICE)
            }
        }
        if (Build.VERSION.SDK_INT >= 34) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.FOREGROUND_SERVICE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.FOREGROUND_SERVICE_LOCATION)
            }
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        } else {
            startSensorService()
        }
    }

    private fun startSensorService() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(Intent(this, SensorService::class.java))
            } else {
                startService(Intent(this, SensorService::class.java))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
