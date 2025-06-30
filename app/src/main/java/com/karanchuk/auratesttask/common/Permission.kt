package com.karanchuk.auratesttask.common

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.ComponentActivity
import androidx.core.content.ContextCompat

fun Context.hasPermission(permission: String): Boolean {
    return ContextCompat.checkSelfPermission(this, permission) ==
            PackageManager.PERMISSION_GRANTED
}

@SuppressLint("RestrictedApi")
inline fun Context.requestPermission(
    permission: String,
    crossinline onPermissionGranted: () -> Unit,
    crossinline onRequestPermission: () -> Unit,
    crossinline onShowRational: () -> Unit,
) {
    if (hasPermission(permission)) {
        onPermissionGranted()
    } else {
        if (ActivityCompat.shouldShowRequestPermissionRationale((this as ComponentActivity), permission)) {
            onShowRational()
        } else {
            onRequestPermission()
        }
    }
}