import BaseService from '../baseService'
import type { Conversation, Message, User } from '@/types/types'

class MessageService extends BaseService {
  constructor() {
    super('messages')
  }

  async getConversations(): Promise<Conversation[]> {
    try {
      const response = await this.get('conversations')
      console.log('MessageService: getConversations response:', response)

      return (response.data || response).map((conv: any) => ({
        userId: conv.userId,
        userName: conv.userName || 'Unknown User',
        itemId: conv.itemId,
        itemName: conv.itemName,
        messages: conv.messages || [],
        unreadCount: conv.unreadCount || 0,
        lastMessage: conv.lastMessage,
        conversationKey: conv.conversationKey
      }))
    } catch (error: any) {
      throw new Error(error.response?.data?.message || 'Failed to load conversations')
    }
  }

  async getMessages(
    userId: number,
    itemId: number,
    page: number = 1,
    limit: number = 25
  ): Promise<{
    messages: Message[]
    currentPage: number
    totalPages: number
    totalMessages: number
  }> {
    try {
      const response = await this.get('', {
        params: {
          userId,
          itemId,
          page,
          limit
        }
      })

      // Check what the actual response structure is
      console.log('API response:', response)

      // Try to access the messages property directly from response or response.data
      const messages = response.messages || (response.data ? response.data.messages : []) || []

      return {
        messages: messages,
        currentPage: response.page || response.data?.page || page,
        totalPages: response.totalPages || response.data?.totalPages || 1,
        totalMessages: response.totalCount || response.data?.totalCount || messages.length
      }
    } catch (error: any) {
      console.error('Error fetching paginated messages:', error)
      throw new Error(error.response?.data?.message || 'Failed to load messages')
    }
  }

  async getConversationsList() {
    try {
      const response = await this.get('conversations/list')
      return response.data || response
    } catch (error :any) {
      console.error('Error fetching conversations list:', error)
      throw new Error(error.message || 'Failed to load conversations list')
    }
  }

  async getConversation(otherUserId: number): Promise<Message[]> {
    try {
      const response = await this.get(`conversation?userId=${otherUserId}`)
      return response.data || response
    } catch (error: any) {
      throw new Error(error.response?.data?.message || 'Failed to load conversation')
    }
  }

  async sendMessage(receiverId: number, content: string, itemId?: number): Promise<Message> {
    console.log(`MessageService: sending to ${receiverId}, content: ${content}, itemId: ${itemId}`)

    try {
      const payload = {
        receiverId: receiverId,
        message: content,
        itemId: itemId // Add itemId to the payload
      }

      const response = await this.post('send', payload)
      return response.data || response
    } catch (error: any) {
      console.error('MessageService: Error sending message:', error)
      throw new Error(error.response?.data?.message || 'Failed to send message')
    }
  }

  async markAsRead(messageId: number): Promise<void> {
    try {
      console.log(`Attempting to mark message ${messageId} as read via API`)
      // Check the exact API endpoint path
      await this.put(`read/${messageId}`, {})
      console.log(`Successfully marked message ${messageId} as read via API`)
    } catch (error: any) {
      console.error(`Error marking message ${messageId} as read:`, error)
      console.error('Status:', error.status, 'Response:', error.response)
      throw new Error('Failed to mark message as read')
    }
  }

  // New methods to handle user and item APIs
  async getUserById(userId: number): Promise<User> {
    try {
      const response = await this.get(`users/${userId}`)
      return response.data || response
    } catch (error: any) {
      console.error('Error fetching user:', error)
      throw new Error(error.response?.data?.message || 'Failed to load user data')
    }
  }
}

export default new MessageService()
