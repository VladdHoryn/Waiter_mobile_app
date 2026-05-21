package com.example.lab_6.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab_6.Model.DataStoreManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val ds = DataStoreManager(app)

    val userName: StateFlow<String> = ds.userNameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "")

    val sortMode: StateFlow<String> = ds.sortModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "All")

    val darkMode: StateFlow<Boolean> = ds.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), false)

    val profileImage: StateFlow<String> = ds.profileImageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "")

    fun saveName(name: String) {
        viewModelScope.launch {
            ds.saveUserName(name)
        }
    }

    fun setSortMode(mode: String) {
        viewModelScope.launch {
            ds.saveSortMode(mode)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            ds.saveDarkMode(enabled)
        }
    }

    fun saveProfileImage(uri: String) {
        viewModelScope.launch {
            ds.saveProfileImage(uri)
        }
    }
}