package com.karanchuk.auratesttask.feature.action

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun ActionScreen(
    state: ActionUiState,
    rotation: Float,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        when {
            state.isError -> Text("Some error is happened, check your internet connection")
            state.isLoading -> CircularProgressIndicator()
            else -> Button(
                onClick = onClick,
                modifier = Modifier.graphicsLayer {
                    rotationZ = rotation
                }
            ) {
                Text("Click to action")
            }
        }
    }
}