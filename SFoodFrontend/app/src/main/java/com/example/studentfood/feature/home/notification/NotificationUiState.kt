package com.example.studentfood.feature.home.notification

import com.example.studentfood.domain.model.common.Notification

data class NotificationUiState(
    val notifications: List<Notification> = emptyList(),
    val unreadCount: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val isEmpty: Boolean
        get() = !isLoading && notifications.isEmpty()
}
