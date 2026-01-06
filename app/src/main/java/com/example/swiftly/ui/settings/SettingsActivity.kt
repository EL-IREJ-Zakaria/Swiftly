package com.example.swiftly.ui.settings

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.swiftly.MainViewModel
import com.example.swiftly.MainViewModelFactory
import com.example.swiftly.data.local.SwiftlyDatabase
import com.example.swiftly.data.repository.AuthRepository
import com.example.swiftly.data.repository.MainRepository
import com.example.swiftly.databinding.ActivitySettingsBinding
import com.example.swiftly.ui.login.LoginActivity
import com.google.firebase.auth.FirebaseAuth

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: MainViewModel by viewModels {
        val database = SwiftlyDatabase.getDatabase(this)
        MainViewModelFactory(MainRepository(database.accountDao(), database.transactionDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupListeners()
        loadPreferences()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbarSettings)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarSettings.setNavigationOnClickListener { finish() }
    }

    private fun setupListeners() {
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            val mode = if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            AppCompatDelegate.setDefaultNightMode(mode)
            
            // Save preference
            val sharedPref = getSharedPreferences("swiftly_prefs", Context.MODE_PRIVATE)
            sharedPref.edit().putBoolean("dark_mode", isChecked).apply()
        }

        binding.btnClearCache.setOnClickListener {
            viewModel.clearCache()
            Toast.makeText(this, "Local cache cleared. Re-syncing...", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            AuthRepository(FirebaseAuth.getInstance()).logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun loadPreferences() {
        val sharedPref = getSharedPreferences("swiftly_prefs", Context.MODE_PRIVATE)
        val isDarkMode = sharedPref.getBoolean("dark_mode", false)
        binding.switchDarkMode.isChecked = isDarkMode
    }
}
