package com.giraso.shaza.utils

import android.util.Log

object Logger {
    private const val  TAG = "AWALA"

    fun d(subTag: String, body: String) {
        Log.d(TAG, "[$subTag]: $body")
    }

    fun e(subTag: String, body: String, throwable: Throwable? ) {
        if (throwable != null) Log.e(TAG, "[$subTag]: $body", throwable) else Log.e(TAG, "[$subTag]: $body")
    }

    fun w(subTag: String, body: String) {
        Log.w(TAG, "[$subTag]: $body")
    }
}