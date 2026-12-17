package com.example.studentfood.feature.admin.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.feature.admin.approval.ApprovalTab

@Composable
fun AdminDashboardRoute(
    viewModel: AdminDashboardViewModel,
    unreadNotificationCount: Int,
    onPendingCountChanged: (Int) -> Unit,
    onOpenApproval: (ApprovalTab) -> Unit,
    onOpenUsers: () -> Unit,
    onOpenBanners: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenUniversities: () -> Unit,
    onOpenTags: () -> Unit,
    onOpenPlaces: () -> Unit,
    onOpenReviews: () -> Unit,
    onOpenSystem: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(uiState.pendingStats.totalPending) {
        onPendingCountChanged(uiState.pendingStats.totalPending)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadDashboardData(isRefresh = false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    AdminDashboardScreen(
        uiState = uiState,
        unreadNotificationCount = unreadNotificationCount,
        onRefresh = { viewModel.loadDashboardData(isRefresh = true) },
        onSelectPeriod = viewModel::selectPeriod,
        onOpenApproval = onOpenApproval,
        onOpenUsers = onOpenUsers,
        onOpenBanners = onOpenBanners,
        onOpenCategories = onOpenCategories,
        onOpenUniversities = onOpenUniversities,
        onOpenTags = onOpenTags,
        onOpenPlaces = onOpenPlaces,
        onOpenReviews = onOpenReviews,
        onOpenSystem = onOpenSystem,
        onOpenNotifications = onOpenNotifications
    )
}
