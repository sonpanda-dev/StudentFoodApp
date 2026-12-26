package com.example.studentfood.feature.home.notification

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.domain.model.common.Notification

@Composable
fun NotificationRoute(
    viewModel: NotificationViewModel,
    onBack: () -> Unit,
    onOpenNotification: (Notification) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.errorMessage) {
        val error = uiState.errorMessage ?: return@LaunchedEffect
        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
        viewModel.consumeError()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    NotificationScreen(
        uiState = uiState,
        onBack = onBack,
        onNotificationClick = { noti ->
            viewModel.markAsRead(noti.getNotificationId())
            onOpenNotification(noti)
        },
        onDeleteNotification = { noti ->
            viewModel.deleteNotification(noti.getNotificationId())
        }
    )
}
