package com.example.studentfood.feature.admin.approval

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentfood.feature.admin.approval.contribution.AdminPlaceContributionsTabContent
import com.example.studentfood.feature.admin.approval.contribution.AdminPlaceContributionsViewModel
import com.example.studentfood.feature.admin.approval.edit.AdminEditsTabContent
import com.example.studentfood.feature.admin.approval.edit.AdminEditsViewModel
import com.example.studentfood.feature.admin.approval.menu.AdminMenuContributionsTabContent
import com.example.studentfood.feature.admin.approval.menu.AdminMenuContributionsViewModel
import com.example.studentfood.feature.admin.approval.owner.AdminOwnerClaimsTabContent
import com.example.studentfood.feature.admin.approval.owner.AdminOwnerClaimsViewModel
import com.example.studentfood.feature.admin.approval.promotion.AdminPromotionsTabContent
import com.example.studentfood.feature.admin.approval.promotion.AdminPromotionsViewModel
import com.example.studentfood.feature.admin.approval.report.AdminReportsTabContent
import com.example.studentfood.feature.admin.approval.report.AdminReportsViewModel
import com.example.studentfood.feature.admin.approval.suggestion.AdminSuggestionsTabContent
import com.example.studentfood.feature.admin.approval.suggestion.AdminSuggestionsViewModel

@Composable
fun AdminApprovalRoute(
    approvalViewModel: AdminApprovalViewModel,
    suggestionsViewModel: AdminSuggestionsViewModel,
    editsViewModel: AdminEditsViewModel,
    reportsViewModel: AdminReportsViewModel,
    claimsViewModel: AdminOwnerClaimsViewModel,
    contributionsViewModel: AdminPlaceContributionsViewModel,
    promotionsViewModel: AdminPromotionsViewModel,
    menuContributionsViewModel: AdminMenuContributionsViewModel,
    initialTab: ApprovalTab,
    onPendingCountChanged: (Int) -> Unit,
    onOpenPlaceDetail: (String) -> Unit,
    onOpenUserProfile: (String) -> Unit,
    onOpenImageFull: (String) -> Unit
) {
    val uiState by approvalViewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    var refreshSignal by remember { mutableIntStateOf(0) }

    LaunchedEffect(uiState.totalPendingAll) {
        onPendingCountChanged(uiState.totalPendingAll)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                approvalViewModel.loadStatistics()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    AdminApprovalScreen(
        uiState = uiState,
        initialTab = initialTab,
        onRefreshAll = {
            approvalViewModel.loadStatistics()
            refreshSignal++
        },
        tabContent = { tab ->
            when (tab) {
                ApprovalTab.SUGGESTIONS -> AdminSuggestionsTabContent(
                    viewModel = suggestionsViewModel,
                    refreshSignal = refreshSignal,
                    onDataChanged = { approvalViewModel.loadStatistics() },
                    onOpenImageFull = onOpenImageFull,
                    onOpenPlaceDetail = onOpenPlaceDetail
                )
                ApprovalTab.EDITS -> AdminEditsTabContent(
                    viewModel = editsViewModel,
                    refreshSignal = refreshSignal,
                    onDataChanged = { approvalViewModel.loadStatistics() },
                    onOpenPlaceDetail = onOpenPlaceDetail,
                    onOpenUserProfile = onOpenUserProfile
                )
                ApprovalTab.REPORTS -> AdminReportsTabContent(
                    viewModel = reportsViewModel,
                    refreshSignal = refreshSignal,
                    onDataChanged = { approvalViewModel.loadStatistics() },
                    onOpenPlaceDetail = onOpenPlaceDetail,
                    onOpenUserProfile = onOpenUserProfile,
                    onOpenImageFull = onOpenImageFull
                )
                ApprovalTab.CLAIMS -> AdminOwnerClaimsTabContent(
                    viewModel = claimsViewModel,
                    refreshSignal = refreshSignal,
                    onDataChanged = { approvalViewModel.loadStatistics() },
                    onOpenPlaceDetail = onOpenPlaceDetail,
                    onOpenUserProfile = onOpenUserProfile,
                    onOpenImageFull = onOpenImageFull
                )
                ApprovalTab.CONTRIBUTIONS -> AdminPlaceContributionsTabContent(
                    viewModel = contributionsViewModel,
                    refreshSignal = refreshSignal,
                    onDataChanged = { approvalViewModel.loadStatistics() },
                    onOpenPlaceDetail = onOpenPlaceDetail,
                    onOpenUserProfile = onOpenUserProfile,
                    onOpenImageFull = onOpenImageFull
                )
                ApprovalTab.PROMOTIONS -> AdminPromotionsTabContent(
                    viewModel = promotionsViewModel,
                    refreshSignal = refreshSignal,
                    onDataChanged = { approvalViewModel.loadStatistics() },
                    onOpenPlaceDetail = onOpenPlaceDetail,
                    onOpenUserProfile = onOpenUserProfile
                )
                ApprovalTab.MENU_CONTRIBUTIONS -> AdminMenuContributionsTabContent(
                    viewModel = menuContributionsViewModel,
                    refreshSignal = refreshSignal,
                    onDataChanged = { approvalViewModel.loadStatistics() },
                    onOpenPlaceDetail = onOpenPlaceDetail,
                    onOpenUserProfile = onOpenUserProfile,
                    onOpenImageFull = onOpenImageFull
                )
            }
        }
    )
}
