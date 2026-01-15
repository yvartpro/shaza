package com.giraso.shaza.utils


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ToastViewModel : ViewModel() {

    private val _toastVisible = MutableStateFlow(false)
    val toastVisible = _toastVisible.asStateFlow()

    private val _toastMessage = MutableStateFlow("")
    val toastMessage = _toastMessage.asStateFlow()

    private val _toastType = MutableStateFlow(ToastType.SUCCESS)
    val toastType = _toastType.asStateFlow()

    fun showToast(message: String, type: ToastType) {
        _toastMessage.value = message
        _toastType.value = type
        _toastVisible.value = true
        viewModelScope.launch {
            delay(3000)
            _toastVisible.value = false
        }
    }
}
