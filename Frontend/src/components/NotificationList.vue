<template>
  <div class="notifications-modal">
    <div class="notifications-container">
      <div class="notifications-header">
        <h2>Notifications</h2>
        <button class="close-button" @click="closeNotifications">&times;</button>
      </div>
      <div class="notifications-list">
        <div
          v-for="(notification, index) in notifications"
          :key="index"
          :class="['notification-item', { 'clickable': notification.clickable }]"
          @click="notification.clickable ? handleNotificationClick(notification) : null"
        >
          <div class="notification-content">
            <div class="notification-text">{{ notification.text }}</div>
            <div class="notification-time">{{ notification.time }}</div>
          </div>
          <div v-if="notification.unread" class="unread-indicator"></div>
        </div>
        <div v-if="notifications.length === 0" class="no-notifications">
          No notifications
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { defineEmits, ref } from 'vue';
import { useRouter } from 'vue-router';

const emit = defineEmits(['close']);
const router = useRouter();

interface Notification {
  id: number;
  text: string;
  time: string;
  clickable: boolean;
  unread: boolean;
  type: 'message' | 'bookmark' | 'reserve' | 'system';
  data?: {
    userId?: number;
    conversationId?: number;
    itemId?: number;
  }
}

// Mock data with different types of notifications
const notifications = ref<Notification[]>([
  {
    id: 1,
    text: 'John Doe sent you a message',
    time: '5 min ago',
    clickable: true,
    unread: true,
    type: 'message',
    data: { userId: 123, conversationId: 456 }
  },
  {
    id: 2,
    text: 'Emma Wilson bookmarked your item "Vintage Table"',
    time: '2 hours ago',
    clickable: false,
    unread: true,
    type: 'bookmark',
    data: { userId: 789, itemId: 101 }
  },
  {
    id: 3,
    text: 'Mark Johnson reserved your item "Antique Chair"',
    time: 'Yesterday',
    clickable: false,
    unread: false,
    type: 'reserve',
    data: { userId: 234, itemId: 102 }
  },
  {
    id: 4,
    text: 'System update completed successfully',
    time: '3 days ago',
    clickable: false,
    unread: false,
    type: 'system'
  }
]);

const closeNotifications = () => {
  emit('close');
};

const handleNotificationClick = (notification: Notification) => {
  if (notification.type === 'message' && notification.data?.conversationId) {
    // Navigate to the conversation
    router.push(`/message`);
    //  router.push(`/messages/${notification.data.conversationId}`);
    closeNotifications();
  }
  // Mark as read
  notification.unread = false;
};
</script>

<style scoped>
.notifications-modal {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.notifications-container {
  width: 400px;
  max-height: 80vh;
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
}

.notifications-header {
  padding: 16px;
  border-bottom: 1px solid #e0e0e0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f8f8f8;
}

.notifications-header h2 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.close-button {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #666;
}

.notifications-list {
  overflow-y: auto;
  max-height: 60vh;
}

.notification-item {
  display: flex;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  justify-content: space-between;
  align-items: center;
}

.notification-item.clickable {
  cursor: pointer;
}

.notification-item.clickable:hover {
  background-color: #f5f5f5;
}

.notification-content {
  flex: 1;
}

.notification-text {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #333;
}

.notification-time {
  font-size: 12px;
  color: #888;
}

.unread-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #4CAF50;
  margin-left: 8px;
}

.no-notifications {
  padding: 20px;
  text-align: center;
  color: #888;
  font-style: italic;
}
</style>
