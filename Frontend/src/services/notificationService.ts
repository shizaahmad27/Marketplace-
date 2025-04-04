// src/services/notificationService.ts
import { apiClient } from '@/services/apiClient';
import type { Notification } from '@/types/types';


export const notificationService = {
  getNotifications: async (): Promise<Notification[]> => {
    try {
      const response = await apiClient.get('/notifications');
      return response.data;
    } catch (error) {
      console.error('Error fetching notifications:', error);
      return [];
    }
  },

  markAsRead: async (notificationId: number): Promise<void> => {
    try {
      await apiClient.put(`/notifications/${notificationId}/read`);
    } catch (error) {
      console.error('Error marking notification as read:', error);
    }
  },

  sendMessageNotification: async (receiverId: number, senderName: string): Promise<void> => {
    try {
      await apiClient.post('/notifications/message', {
        receiverId,
        senderName
      });
    } catch (error) {
      console.error('Error sending message notification:', error);
    }
  }
};
