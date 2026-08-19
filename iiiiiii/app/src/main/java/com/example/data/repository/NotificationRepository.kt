package com.example.data.repository

import com.example.data.demo.DemoDataSeeder
import com.example.data.model.AppNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class NotificationRepository {

    private val _notifications = MutableStateFlow<List<AppNotification>>(DemoDataSeeder.getSampleNotifications())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    fun addNotification(notification: AppNotification) {
        _notifications.value = listOf(notification) + _notifications.value
    }

    fun markAsRead(notificationId: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == notificationId) it.copy(isRead = true) else it
        }
    }

    fun markAllAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    fun resetToDemoData() {
        _notifications.value = DemoDataSeeder.getSampleNotifications()
    }
}
