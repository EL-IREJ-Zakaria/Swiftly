package com.example.swiftly

import androidx.lifecycle.*
import com.example.swiftly.data.local.entity.Account
import com.example.swiftly.data.local.entity.Transaction
import com.example.swiftly.data.repository.MainRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

class MainViewModel(private val repository: MainRepository) : ViewModel() {

    val accounts: LiveData<List<Account>> = repository.allAccounts.asLiveData()

    private val _filterType = MutableStateFlow("All")
    val transactions: LiveData<List<Transaction>> = _filterType.flatMapLatest { type ->
        if (type == "All") {
            repository.allTransactions
        } else {
            repository.getTransactionsByType(type)
        }
    }.asLiveData()

    private val _isOffline = MutableLiveData<Boolean>(false)
    val isOffline: LiveData<Boolean> = _isOffline

    fun setFilter(type: String) {
        _filterType.value = type
    }

    fun setOfflineStatus(offline: Boolean) {
        _isOffline.value = offline
    }

    fun refreshData() {
        viewModelScope.launch {
            repository.refreshData()
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearCache()
        }
    }
}
