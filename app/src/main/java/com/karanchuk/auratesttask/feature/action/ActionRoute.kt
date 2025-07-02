package com.karanchuk.auratesttask.feature.action

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.bundleOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavDeepLinkBuilder
import com.karanchuk.auratesttask.ActionScreenDestinationArgs
import com.karanchuk.auratesttask.AuraTestTaskDestinations
import com.karanchuk.auratesttask.common.callPhone
import com.karanchuk.auratesttask.common.openAppSettings
import com.karanchuk.auratesttask.common.openNotificationSettings
import com.karanchuk.auratesttask.common.requestPermission
import com.karanchuk.auratesttask.common.sendNotification

@SuppressLint("MissingPermission")
@Composable
fun ActionRoute(
    vm: ActionViewModel,
    navController: NavController,
    arguments: Bundle?,
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val buttonRotation = remember { Animatable(0f) }

    val pendingIntent = remember(context, navController.graph) {
        NavDeepLinkBuilder(context)
            .setGraph(navController.graph)
            .setDestination(
                destRoute = AuraTestTaskDestinations.ACTION_SCREEN_ROUTE,
                args = bundleOf(
                    ActionScreenDestinationArgs.IS_OPEN_CONTACT_CHOOSER to true,
                )
            )
            .createPendingIntent()
    }

    fun sendNotification() {
        context.sendNotification(pendingIntent = pendingIntent)
        vm.reduce(ActionUiEvent.ActionCompleted)
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                sendNotification()
            }
        }
    )

    val pickContactLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact(),
        onResult = { contactUri ->
            contactUri?.let {
                context.callPhone(contactUri = it)
            }
            vm.reduce(ActionUiEvent.ActionCompleted)
        }
    )

    val callPhonePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                pickContactLauncher.launch(null)
            }
        }
    )

    fun requestCallPermission() {
        context.requestPermission(
            permission = Manifest.permission.CALL_PHONE,
            onPermissionGranted = {
                pickContactLauncher.launch(null)
            },
            onRequestPermission = {
                callPhonePermissionLauncher.launch(Manifest.permission.CALL_PHONE)
            },
            onShowRational = {
                Toast.makeText(context, "Please grant phone permission!", Toast.LENGTH_LONG).show()
                context.openAppSettings()
            }
        )
    }

    val readContactPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                requestCallPermission()
            }
        }
    )

    LaunchedEffect(arguments) {
        vm.reduce(ActionUiEvent.ArgumentsReceived(arguments))
    }

    LaunchedEffect(vm.effects) {
        vm.effects.collect { effect ->
            when (effect) {
                ActionEffect.Animate360 -> {
                    buttonRotation.animateTo(
                        targetValue = buttonRotation.value + 360f
                    )
                    vm.reduce(ActionUiEvent.ActionCompleted)
                }
                ActionEffect.ShowContactChooser -> {
                    context.requestPermission(
                        permission = Manifest.permission.READ_CONTACTS,
                        onPermissionGranted = {
                            requestCallPermission()
                        },
                        onRequestPermission = {
                            readContactPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                        },
                        onShowRational = {
                            Toast.makeText(context, "Please grant contacts, phone permissions!", Toast.LENGTH_LONG).show()
                            context.openAppSettings()
                        }
                    )
                }
                ActionEffect.ShowNotification -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        context.requestPermission(
                            permission = Manifest.permission.POST_NOTIFICATIONS,
                            onPermissionGranted = {
                                sendNotification()
                            },
                            onRequestPermission = {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            },
                            onShowRational = {
                                Toast.makeText(context, "Please grant notification permission!", Toast.LENGTH_LONG).show()
                                context.openNotificationSettings()
                            }
                        )
                    } else {
                        sendNotification()
                    }
                }
                ActionEffect.ShowToast -> {
                    Toast.makeText(context, "Action is Toast!", Toast.LENGTH_SHORT).show()
                    vm.reduce(ActionUiEvent.ActionCompleted)
                }
            }
        }
    }

    ActionScreen(
        state = uiState,
        rotation = buttonRotation.value,
        onClick = { vm.reduce(ActionUiEvent.ButtonClicked) },
    )
}
