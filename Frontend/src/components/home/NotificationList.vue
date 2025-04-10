// @ts-nocheck
<script setup lang="ts">
/**
 * NotificationList.vue
 * Manages a dropdown notification list with different notification types.
 * It handles fetching, displaying, and navigating based on notification content.
 */
import { defineEmits, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { type Notification, notificationService } from '@/services/notification/notificationService'
import { Bell, Mail, Bookmark, ShoppingCart, CalendarCheck, Star } from 'lucide-vue-next';

const emit = defineEmits(['close'])
const router = useRouter()
const { t } = useI18n()

const notifications = ref<Notification[]>([])

onMounted(async () => {
  await fetchNotifications()
})

// Retrieves notifications from the service and updates the local state
const fetchNotifications = async () => {
  try {
    notifications.value = await notificationService.getNotifications()
    console.log('Fetched notifications:', notifications.value)
  } catch (error) {
    console.error('Error fetching notifications:', error)
  }
}

// Maps notification types to their corresponding icon components
const getIconClass = (notification: Notification) => {
  switch (notification.type) {
    case 'message':
      return Mail
    case 'bookmark':
      return Bookmark
    case 'reserved':
      return CalendarCheck
    case 'bought':
      return ShoppingCart
    case 'rating':
      return Star
    default:
      return Bell
  }
}

// Formats timestamps into relative time (minutes/hours ago) or date
const formatTime = (timestamp: string) => {
  const date = new Date(timestamp)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  // If less than 24 hours, show relative time
  if (diff < 86400000) {
    const hours = Math.floor(diff / 3600000)
    if (hours < 1) {
      const minutes = Math.floor(diff / 60000)
      return minutes <= 0 ? t('time.justNow') : t('time.minutesAgo', { minutes })
    }
    return t('time.hoursAgo', { hours })
  }

  // Otherwise show the date
  return date.toLocaleDateString()
}

// Safely parses the notification data field which may be a string or object
const parseNotificationData = (notification: Notification) => {
  if (!notification.data) return {}

  // If data is already an object, return it
  if (typeof notification.data === 'object') return notification.data

  // If data is a string, parse it
  try {
    return JSON.parse(notification.data)
  } catch (e) {
    console.error('Error parsing notification data:', e)
    return {}
  }
}

// Handles notification clicks - marks as read and navigates to relevant page
const handleNotificationClick = async (notification: Notification) => {
  if (!notification.clickable) return

  try {
    await notificationService.markAsRead(notification.id)
    notification.unread = false

    const parsedData = parseNotificationData(notification)

    if (notification.type === 'message') {
      await router.push({
        path: '/message',
        query: {userId: parsedData.userId?.toString()},
      })
    } else if (
      notification.type === 'sold' ||
      notification.type === 'reserved' ||
      notification.type === 'bookmark' ||
      notification.type === 'bought' ||
      notification.type === 'rating'
    ) {
      console.log('Navigating to sold item:', parsedData.itemId)
      await router.push({
        path: `/item/${parsedData.itemId}`,
      })
    }

    emit('close')
  } catch (error) {
    console.error('Error handling notification click:', error)
  }
}

// Generates localized notification messages with context data
const getNotificationMessage = (notification: Notification) => {
  const parsedData = parseNotificationData(notification)
  console.log('Notification data:', parsedData.itemId)

  switch (notification.type) {
    case 'message':
      return t('notifications.newMessage', { name: parsedData.name })
    case 'sold':
      return t('notifications.itemSold', { item: parsedData.name })
    case 'reserved':
      return t('notifications.itemReserved', { item: parsedData.name })
    case 'bookmark':
      return t('notifications.itemBookmarked', { item: parsedData.name })
    case 'bought':
      return t('notifications.itemBought', { item: parsedData.name })
    case 'rating':
      return t('notifications.newRating', { item: parsedData.name, rating: parsedData.rating })

    default:
      return t('notifications.newNotification')
  }
}
</script>

<template>
  <div class="notification-list-container">
    <div class="notification-header">
      <h3>{{ t('notifications.title') }}</h3>
      <button @click="$emit('close')" class="close-button">×</button>
    </div>

    <div v-if="notifications.length === 0" class="no-notifications">
      {{ t('notifications.empty') }}
    </div>

    <div v-else class="notification-items">
      <div
        v-for="notification in notifications"
        :key="notification.id"
        :class="['notification-item', notification.unread ? 'unread' : '']"
        @click="handleNotificationClick(notification)"
      >
        <div class="notification-icon">
          <component :is="getIconClass(notification)" class="notification-icon" />
        </div>
        <div class="notification-content">
          <div class="notification-message">
            {{ getNotificationMessage(notification) }}
          </div>
          <div class="notification-time">
            {{ formatTime(notification.time) }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.notification-list-container {
  position: absolute;
  top: 60px;
  right: 20px;
  width: 320px;
  max-height: 480px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #eee;
}

.notification-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.close-button {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #666;
}

.notification-items {
  overflow-y: auto;
  max-height: 400px;
}

.notification-item {
  display: flex;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}

.notification-item:hover {
  background-color: #f9f9f9;
}

.notification-item.unread {
  background-color: #f0f7ff;
}

.notification-icon {
  margin-right: 12px;
  color: #1890ff;
  width: 24px;
  text-align: center;
}

.notification-content {
  flex: 1;
}

.notification-message {
  font-size: 14px;
  margin-bottom: 4px;
}

.notification-time {
  font-size: 12px;
  color: #999;
}

.no-notifications {
  padding: 24px 16px;
  text-align: center;
  color: #999;
}
</style>
