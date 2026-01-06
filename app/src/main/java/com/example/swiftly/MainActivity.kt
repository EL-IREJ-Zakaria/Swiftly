package com.example.swiftly

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.swiftly.data.local.SwiftlyDatabase
import com.example.swiftly.data.local.entity.Transaction
import com.example.swiftly.data.repository.MainRepository
import com.example.swiftly.databinding.ActivityMainBinding
import com.example.swiftly.ui.dashboard.AccountAdapter
import com.example.swiftly.ui.dashboard.TransactionAdapter
import com.example.swiftly.ui.dashboard.TransactionDetailBottomSheet
import com.example.swiftly.ui.settings.SettingsActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels {
        val database = SwiftlyDatabase.getDatabase(this)
        MainViewModelFactory(MainRepository(database.accountDao(), database.transactionDao()))
    }

    private val accountAdapter = AccountAdapter()
    private val transactionAdapter = TransactionAdapter { transaction ->
        showTransactionDetails(transaction)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Apply theme before setContentView
        applySavedTheme()
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerViews()
        setupListeners()
        observeViewModel()
        monitorConnectivity()

        viewModel.refreshData()
    }

    private fun applySavedTheme() {
        val sharedPref = getSharedPreferences("swiftly_prefs", Context.MODE_PRIVATE)
        val isDarkMode = sharedPref.getBoolean("dark_mode", false)
        val mode = if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    private fun setupRecyclerViews() {
        binding.rvAccounts.adapter = accountAdapter
        binding.rvTransactions.adapter = transactionAdapter
    }

    private fun setupListeners() {
        binding.chipGroupFilters.setOnCheckedChangeListener { _, checkedId ->
            val filter = when (checkedId) {
                R.id.chip_income -> "Income"
                R.id.chip_expenses -> "Expense"
                else -> "All"
            }
            viewModel.setFilter(filter)
        }

        binding.fabSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnNotifications.setOnClickListener {
            // Placeholder: Show Notification History or Action Center
            Toast.makeText(this, "Action Center opening...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        viewModel.accounts.observe(this) { accounts ->
            accountAdapter.submitList(accounts)
        }

        viewModel.transactions.observe(this) { transactions ->
            transactionAdapter.submitList(transactions)
        }

        viewModel.isOffline.observe(this) { isOffline ->
            binding.tvOfflineStatus.visibility = if (isOffline) View.VISIBLE else View.GONE
            // Visual Ghost Mode
            if (isOffline) {
                binding.main.alpha = 0.7f
                binding.tvOfflineStatus.text = "Offline Mode - Last sync: Just now"
            } else {
                binding.main.alpha = 1.0f
            }
        }
    }

    private fun showTransactionDetails(transaction: Transaction) {
        val bottomSheet = TransactionDetailBottomSheet(transaction)
        bottomSheet.show(supportFragmentManager, TransactionDetailBottomSheet.TAG)
    }

    private fun monitorConnectivity() {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(networkRequest, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                runOnUiThread { viewModel.setOfflineStatus(false) }
            }

            override fun onLost(network: Network) {
                runOnUiThread { viewModel.setOfflineStatus(true) }
            }
        })
    }
}
