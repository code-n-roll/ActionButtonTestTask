package com.karanchuk.auratesttask.feature.action

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.app.ComponentActivity
import com.karanchuk.auratesttask.common.hasPermission
import com.karanchuk.auratesttask.common.openNotificationSettings
import com.karanchuk.auratesttask.common.sendNotification

@SuppressLint("RestrictedApi", "MissingPermission")
@Composable
fun ActionRoute(
    vm: ActionViewModel
) {
    val uiState by vm.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val buttonRotation = remember { Animatable(0f) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                context.sendNotification()
            }
        }
    )

    LaunchedEffect(vm.effects) {
        vm.effects.collect { effect ->
            when (effect) {
                ActionEffect.Animate360 -> {
                    buttonRotation.animateTo(
                        targetValue = buttonRotation.value + 360f
                    )
                }
                ActionEffect.ShowContactChooser -> {
                    // TODO: not implemented
                }
                ActionEffect.ShowNotification -> {
                    if (context.hasPermission(Manifest.permission.POST_NOTIFICATIONS)) {
                        context.sendNotification()
                    } else {
                        if (ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.POST_NOTIFICATIONS)) {
                            Toast.makeText(context, "Please grant notification permission!", Toast.LENGTH_SHORT).show()
                            context.openNotificationSettings()
                        } else {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationLauncher.launch(
    //                            arrayOf(
                                    Manifest.permission.POST_NOTIFICATIONS
    //                            )
                                )
                            }
                        }
                    }
                }
                ActionEffect.ShowToast -> Toast.makeText(context, "Action is Notification!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    ActionScreen(
        state = uiState,
        rotation = buttonRotation.value,
        onClick = vm::onButtonClick,
    )
}
