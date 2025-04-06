<!-- src/components/NotificationList.vue -->
    <template>
      <div class="notification-list-container">
        <div class="notification-header">
          <h3>{{ $t('notifications.title') }}</h3>
          <button @click="$emit('close')" class="close-button">×</button>
        </div>

        <div v-if="notifications.length === 0" class="no-notifications">
          {{ $t('notifications.empty') }}
        </div>

        <div v-else class="notification-items">
          <div
            v-for="notification in notifications"
            :key="notification.id"
            :class="['notification-item', notification.unread ? 'unread' : '']"
            @click="handleNotificationClick(notification)"
          >
            <div class="notification-icon">
              <i :class="getIconClass(notification)"></i>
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

    <script setup lang="ts">
    import { ref, defineEmits, onMounted } from 'vue';
    import { useRouter } from 'vue-router';
    import { useI18n } from 'vue-i18n';
    import { notificationService, type Notification } from '@/services/notificationService';

    const emit = defineEmits(['close']);
    const router = useRouter();
    const { t } = useI18n();

    const notifications = ref<Notification[]>([]);

    onMounted(async () => {
      await fetchNotifications();
    });

    const fetchNotifications = async () => {
      try {
        notifications.value = await notificationService.getNotifications();
      } catch (error) {
        console.error('Error fetching notifications:', error);
      }
    };

    const getIconClass = (notification: Notification) => {
      switch (notification.type) {
        case 'message': return 'fas fa-envelope';
        case 'bookmark': return 'fas fa-bookmark';
        case 'reserve': return 'fas fa-calendar-check';
        default: return 'fas fa-bell';
      }
    };

    const getNotificationMessage = (notification: Notification) => {
      switch (notification.type) {
        case 'message':
          return t('notifications.newMessage', { name: notification.data?.name });
        case 'bookmark':
          return t('notifications.newBookmark', { item: notification.data?.itemName });
        case 'reserve':
          return t('notifications.newReservation', { item: notification.data?.itemName });
        default:
          return t('notifications.newNotification');
      }
    };

    const formatTime = (timestamp: string) => {
      const date = new Date(timestamp);
      const now = new Date();
      const diff = now.getTime() - date.getTime();

      // If less than 24 hours, show relative time
      if (diff < 86400000) {
        const hours = Math.floor(diff / 3600000);
        if (hours < 1) {
          const minutes = Math.floor(diff / 60000);
          return minutes <= 0 ? t('time.justNow') : t('time.minutesAgo', { minutes });
        }
        return t('time.hoursAgo', { hours });
      }

      // Otherwise show the date
      return date.toLocaleDateString();
    };

    const handleNotificationClick = async (notification: Notification) => {
      if (!notification.clickable) return;

      try {
        // Mark as read
        await notificationService.markAsRead(notification.id);
        notification.unread = false;

        // Navigate based on notification type
        if (notification.type === 'message') {
          router.push({
            path: '/message',
            query: { userId: notification.data?.userId?.toString() }
          });
        } else if (notification.type === 'bookmark' || notification.type === 'reserve') {
          router.push({
            path: `/item/${notification.data?.itemId}`
          });
        }

        emit('close');
      } catch (error) {
        console.error('Error handling notification click:', error);
      }
    };
    </script>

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
