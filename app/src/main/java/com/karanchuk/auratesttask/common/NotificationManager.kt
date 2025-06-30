package com.karanchuk.auratesttask.common

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.os.bundleOf
import androidx.navigation.NavController
import androidx.navigation.NavDeepLinkBuilder
import com.karanchuk.auratesttask.AuraTestTaskDestinations
import com.karanchuk.auratesttask.R
import timber.log.Timber

private const val CHANNEL_ID = "general_notification_id"
private const val CHANNEL_NAME = "General Notifications"
private const val NOTIFICATION_ID = 1001

fun Context.createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "General app notifications"
        }
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }
}

@RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
fun Context.sendNotification(
    navController: NavController,
) {
    createNotificationChannel()

    val pendingIntent = NavDeepLinkBuilder(this)
        .setGraph(navController.graph)
        .setDestination(AuraTestTaskDestinations.ACTION_SCREEN_ROUTE, args = bundleOf("isOpenContactChooser" to true))
        .createPendingIntent()

    val notification = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_foreground)
        .setContentText("Action is notification!")
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()

    NotificationManagerCompat.from(this)
        .notify(NOTIFICATION_ID, notification)
}

fun Context.openNotificationSettings() {
    val intent = Intent()
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        intent.action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
        intent.putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    } else {
        intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
        intent.data = Uri.fromParts("package", packageName, null)
    }
    try {
        startActivity(intent)
    } catch (e: Exception) {
        Timber.e(e)
    }
}

fun Context.openAppSettings() {
    val intent = Intent()
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
    intent.data = Uri.fromParts("package", packageName, null)

    try {
        startActivity(intent)
    } catch (e: Exception) {
        Timber.e(e)
    }
}