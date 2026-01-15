package com.giraso.shaza.utils

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PermissionViewModel : ViewModel() {

    private val _permissionsState = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val permissionsState = _permissionsState.asStateFlow()

    fun onPermissionsResult(result: Map<String, Boolean>) {
        _permissionsState.value += result
    }
    fun setPermission(permission: String, granted: Boolean) {
        _permissionsState.value += (permission to granted)
    }
    fun allGranted(vararg permissions: String): Boolean {
        val current = _permissionsState.value
        return permissions.all { current[it] == true }
    }
}
