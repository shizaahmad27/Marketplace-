// src/services/message/messageService.ts
import BaseService from "../baseService";
import type { Message, Conversation } from "@/types/types";

class MessageService extends BaseService {
  constructor() {
    // All endpoints will be prefixed with /api/messages by BaseService
    super('messages');
  }

  async getConversations(): Promise<Conversation[]> {
    try {
      const response = await this.get('conversations');
      console.log('Conversations fetched:', response);

      // Handle the user ID 1 to 2 mapping on the service level
      return (response.data || response).map((conv: any) => ({
        userId: conv.userId === 1 ? 2 : conv.userId, // Apply the user ID fix here
        userName: conv.userName || 'Unknown User',
        messages: conv.messages || [],
        unreadCount: conv.unreadCount || 0,
        lastMessage: conv.lastMessage
      }));
    } catch (error: any) {
      console.error('Error fetching conversations:', error);
      throw new Error(error.response?.data?.message || "Failed to load conversations");
    }
  }

  async getConversation(otherUserId: number): Promise<Message[]> {
    // Apply the user ID fix at the service level
    const adjustedUserId = otherUserId === 1 ? 2 : otherUserId;

    try {
      const response = await this.get(`conversation/${adjustedUserId}`);
      return response.data || response;
    } catch (error: any) {
      console.error('Error fetching conversation:', error);
      throw new Error(error.response?.data?.message || "Failed to load conversation");
    }
  }

async sendMessage(receiverId: number, content: string): Promise<Message> {
  console.log(`MessageService: sending to ${receiverId}, content: ${content}`);

  try {
    const payload = {
      receiverId: receiverId,
      message: content  // Changed from content to message
    };

    const response = await this.post('send', payload);
    return response.data || response;  } catch (error: any) {
    console.error('MessageService: Error sending message:', error);
    throw new Error(error.response?.data?.message || "Failed to send message");
  }
}
  async markAsRead(messageId: number): Promise<void> {
    try {
      await this.put(`read/${messageId}`, {});
    } catch (error: any) {
      console.error('Error marking message as read:', error);
      throw new Error(error.response?.data?.message || "Failed to mark message as read");
    }
  }
}

export default new MessageService();
