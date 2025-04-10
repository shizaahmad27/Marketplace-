/**
 * @fileoverview Service for managing user notifications, including API interactions and browser notifications.
 */

import BaseService from '../baseService'

/**
 * Interface representing a notification object.
 *
 * @interface Notification
 */
export interface Notification {
  /** Unique identifier for the notification */
  id: number
  /** Whether the notification has been read */
  read: boolean
  /** The type of notification */
  type: string
  /** The content/message of the notification */
  content: string
  /** Timestamp when the notification was created */
  createdAt?: string
  /** Additional data related to the notification */
  data?: any
  /** Whether the notification can be clicked to perform an action */
  clickable?: boolean
  /** Time representation (might be formatted differently from createdAt) */
  time?: string
}

/**
 * Service class for handling notification operations.
 * Manages both server-side notifications and browser notifications.
 * @extends BaseService
 */
class NotificationService extends BaseService {
  /**
   * Creates a new NotificationService instance.
   * Initializes the base service with 'notifications' endpoint.
   */
  constructor() {
    super('notifications')
  }

  /**
   * Fetches all notifications for the current user.
   *
   * @returns Promise<Notification[]> A promise that resolves to an array of notification objects
   * @throws Error If the notifications could not be loaded
   */
  async getNotifications(): Promise<Notification[]> {
    try {
      const response = await this.get('')
      return response.data || response
    } catch (error: any) {
      console.error('Error fetching notifications:', error)
      throw new Error(error.response?.data?.message || 'Failed to load notifications')
    }
  }

  /**
   * Marks a specific notification as read.
   *
   * @param notificationId - The ID of the notification to mark as read
   * @returns Promise<void> A promise that resolves when the notification is marked as read
   * @throws Error If the notification could not be marked as read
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
   * Marks all notifications for the current user as read.
   *
   * @returns Promise<void> A promise that resolves when all notifications are marked as read
   * @throws Error If the notifications could not be marked as read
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
   * Sends a notification when a message is sent.
   * This creates a server-side notification.
   *
   * @param recipientId - The ID of the notification recipient
   * @param senderName - The name of the message sender
   * @returns Promise<void> A promise that resolves when the notification is sent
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
   * Requests permission for displaying browser notifications.
   * Should be called in response to a user action (like a button click).
   */
  requestBrowserPermission(): void {
    if (window.Notification && window.Notification.permission !== 'granted') {
      window.Notification.requestPermission()
    }
  }

  /**
   * Shows a browser notification if permissions are granted and the window isn't focused.
   *
   * @param title - The title of the notification
   * @param message - The body text of the notification
   */
  showBrowserNotification(title: string, message: string): void {
    if (
      window.Notification &&
      window.Notification.permission === 'granted' &&
      !document.hasFocus()
    ) {
      const notification = new window.Notification(title, {
        body: message,
      })

      notification.onclick = () => {
        window.focus()
        notification.close()
      }
    }
  }
}

export const notificationService = new NotificationService()
