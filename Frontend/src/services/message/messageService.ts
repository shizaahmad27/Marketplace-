/**
 * @fileoverview Service for managing user messages, conversations, and related operations.
 */

import BaseService from '../baseService'
import type { Conversation, Message, User } from '@/types/types'

/**
 * Service class for handling messaging functionality between users.
 * @extends BaseService
 */
class MessageService extends BaseService {
  /**
   * Creates a new MessageService instance.
   * Initializes the base service with 'messages' endpoint.
   */
  constructor() {
    super('messages')
  }

  /**
   * Retrieves all conversations for the current user.
   *
   * @returns Promise<Conversation[]> A promise that resolves to an array of conversation objects
   * @throws Error If the conversations could not be loaded
   */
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

  /**
   * Retrieves messages between the current user and another user regarding a specific item.
   * Supports pagination.
   *
   * @param userId - The ID of the other user in the conversation
   * @param itemId - The ID of the item being discussed
   * @param page - The page number to retrieve
   * @param limit - The number of messages per page
   * @returns Promise<Object> A promise that resolves to an object containing messages and pagination info
   * @throws Error If the messages could not be loaded
   */
  async getMessages(
    userId: number,
    itemId: number,
    page: number = 1,
    limit: number = 10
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

  /**
   * Retrieves a simplified list of all conversations.
   *
   * @returns Promise<any> A promise that resolves to a list of conversations
   * @throws Error If the conversations list could not be loaded
   */
  async getConversationsList() {
    try {
      const response = await this.get('conversations/list')
      return response.data || response
    } catch (error :any) {
      console.error('Error fetching conversations list:', error)
      throw new Error(error.message || 'Failed to load conversations list')
    }
  }

  /**
   * Retrieves a conversation with a specific user.
   *
   * @param otherUserId - The ID of the user to get the conversation with
   * @returns Promise<Message[]> A promise that resolves to an array of message objects
   * @throws Error If the conversation could not be loaded
   */
  async getConversation(otherUserId: number): Promise<Message[]> {
    try {
      const response = await this.get(`conversation?userId=${otherUserId}`)
      return response.data || response
    } catch (error: any) {
      throw new Error(error.response?.data?.message || 'Failed to load conversation')
    }
  }

  /**
   * Sends a message to another user.
   *
   * @param receiverId - The ID of the message recipient
   * @param content - The message content
   * @param itemId - Optional ID of the item related to the message
   * @returns Promise<Message> A promise that resolves to the sent message object
   * @throws Error If the message could not be sent
   */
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

  /**
   * Marks a specific message as read.
   *
   * @param messageId - The ID of the message to mark as read
   * @returns Promise<void> A promise that resolves when the message is marked as read
   * @throws Error If the message could not be marked as read
   */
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

  /**
   * Retrieves user information by ID.
   *
   * @param userId - The ID of the user to retrieve
   * @returns Promise<User> A promise that resolves to the user object
   * @throws Error If the user data could not be loaded
   */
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
