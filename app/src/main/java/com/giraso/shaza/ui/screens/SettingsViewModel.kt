package com.giraso.shaza.ui.screens

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.giraso.shaza.worker.SyncWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.lifecycle.SavedStateHandle
import com.giraso.shaza.domain.repository.ClientRepository
import com.giraso.shaza.domain.repository.RentalRepository

class SettingsViewModel(
  @SuppressLint("StaticFieldLeak") private val context: android.content.Context,
  private val workManager: WorkManager
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state = _state.asStateFlow()

    init {
        loadLastSyncTime()
    }

    fun loadLastSyncTime() {
        // Load from SharedPreferences or database
        val prefs = context.getSharedPreferences("shaza_prefs", android.content.Context.MODE_PRIVATE)
        val lastSync = prefs.getLong("last_sync_time", 0)
        
        if (lastSync > 0) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            _state.value = _state.value.copy(
                lastSyncTime = dateFormat.format(Date(lastSync))
            )
        }
    }

    fun triggerSync() {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isSyncing = true, syncError = null)
                
                // Trigger WorkManager sync
                val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>().build()
                workManager.enqueue(syncRequest)
                
                // Save sync time
                val prefs = context.getSharedPreferences("shaza_prefs", android.content.Context.MODE_PRIVATE)
                prefs.edit().putLong("last_sync_time", System.currentTimeMillis()).apply()
                
                loadLastSyncTime()
                _state.value = _state.value.copy(isSyncing = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSyncing = false,
                    syncError = e.message
                )
            }
        }
    }

    fun clearImageCache() {
        viewModelScope.launch {
            try {
                // Delete all cached images
                val filesDir = context.filesDir
                filesDir.listFiles()?.forEach { file ->
                    if (file.name.startsWith("garment_") && file.name.endsWith(".jpg")) {
                        file.delete()
                    }
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(syncError = "Erreur lors de la suppression du cache")
            }
        }
    }
}

data class SettingsState(
    val lastSyncTime: String? = null,
    val isSyncing: Boolean = false,
    val syncError: String? = null
)
