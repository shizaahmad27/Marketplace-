import BaseService from '@/services/baseService';
import type { CustomNotification } from '@/types/types';
export type Notification = CustomNotification;

export class NotificationService extends BaseService {
  constructor() {
    super('notifications');
  }

  async getNotifications(): Promise<CustomNotification[]> {
    try {
      return await this.get();
    } catch (error) {
      console.error('Error fetching notifications:', error);
      return [];
    }
  }

  async markAsRead(notificationId: number): Promise<void> {
    try {
      await this.put(`${notificationId}/read`, {});
    } catch (error) {
      console.error('Error marking notification as read:', error);
    }
  }

  async sendMessageNotification(receiverId: number, senderName: string): Promise<void> {
    try {
      await this.post('message', {
        receiverId,
        senderName
      });
    } catch (error) {
      console.error('Error sending message notification:', error);
    }
  }
}

export const notificationService = new NotificationService();
