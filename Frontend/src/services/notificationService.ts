import BaseService from './baseService'

// Define a local interface instead of importing it
interface NotificationType {
  id: number
  read: boolean
  type: string
  content: string
  // Add other properties as needed
  createdAt?: string
}

class NotificationService extends BaseService {
  constructor() {
    super('notifications')
  }

  /**
   * Fetch all notifications for the current user
   */
  async getNotifications(): Promise<NotificationType[]> {
    try {
      const response = await this.get('')
      return response.data || response
    } catch (error: any) {
      console.error('Error fetching notifications:', error)
      throw new Error(error.response?.data?.message || 'Failed to load notifications')
    }
  }

  /**
   * Mark a notification as read
   */
  async markAsRead(notificationId: number): Promise<void> {
    try {
      await this.put(`${notificationId}/read`, {})
    } catch (error: any) {
      console.error(`Error marking notification ${notificationId} as read:`, error)
      throw new Error('Failed to mark notification as read')
    }
  }

  /**
   * Mark all notifications as read
   */
  async markAllAsRead(): Promise<void> {
    try {
      await this.put('read-all', {})
    } catch (error: any) {
      console.error('Error marking all notifications as read:', error)
      throw new Error('Failed to mark all notifications as read')
    }
  }

  /**
   * Send a notification when a message is sent
   */
  async sendMessageNotification(recipientId: number, senderName: string): Promise<void> {
    try {
      const payload = {
        recipientId,
        type: 'MESSAGE',
        content: `${senderName} sent you a message`,
      }

      await this.post('send', payload)
    } catch (error: any) {
      console.error('Error sending message notification:', error)
      // Don't throw here to prevent blocking message sending flow
      console.warn('Notification could not be sent but message flow will continue')
    }
  }

  /**
   * Request permission for browser notifications
   */
  requestBrowserPermission(): void {
    if (window.Notification && window.Notification.permission !== 'granted') {
      window.Notification.requestPermission()
    }
  }

  /**
   * Show a browser notification
   */
  showBrowserNotification(title: string, message: string): void {
    if (
      window.Notification &&
      window.Notification.permission === 'granted' &&
      !document.hasFocus()
    ) {
      const notification = new window.Notification(title, {
        body: message,
        icon: '/favicon.ico',
      })

      notification.onclick = () => {
        window.focus()
        notification.close()
      }
    }
  }
}

export const notificationService = new NotificationService()
