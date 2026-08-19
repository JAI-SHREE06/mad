package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.AppNotification
import com.example.data.repository.NotificationRepository
import kotlinx.coroutines.flow.StateFlow

class NotificationViewModel(
    private val repository: NotificationRepository = NotificationRepository()
) : ViewModel() {

    val notifications: StateFlow<List<AppNotification>> = repository.notifications

    fun markAsRead(id: String) {
        repository.markAsRead(id)
    }

    fun markAllAsRead() {
        repository.markAllAsRead()
    }

    fun reloadDemoNotifications() {
        repository.resetToDemoData()
    }
}
