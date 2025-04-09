// src/stores/messageStore.ts
import { defineStore } from 'pinia'
import messageService from '@/services/message/messageService'
import socketService from '@/services/message/socketService.ts'
import { notificationService } from '@/services/notification/notificationService'
import type { Conversation, Message } from '@/types/types'
import { useAuthStore } from './auth'
/**
 * Message store for managing user conversations and messages
 * @returns Object Pinia store with state, getters, and actions for message management
 */
export const useMessageStore = defineStore('message', {
  /**
   * State for message management
   */
  state: () => ({
    conversations: [] as Conversation[],
    selectedConversationKey: null as string | null,
    isLoading: false,
    error: null as string | null,
    lastFetchTime: null as Date | null,
    cacheExpirationTime: 5,
    typingUsers: {} as Record<string, { userId: number; timestamp: number }>,
    messagesPerPage: 10,
    currentPage: 1,
    hasMoreMessages: false,
  }),

  getters: {
    /**
     * Gets the currently selected conversation
     * @returns Conversation The selected conversation or null if none selected
     */
    selectedConversation: (state) => {
      if (!state.selectedConversationKey) return null
      return state.conversations.find(
        (c) => `${c.userId}-${c.itemId}` === state.selectedConversationKey,
      )
    },

    /**
     * Groups messages by date for the selected conversation
     * @returns Message[] Messages grouped by date (YYYY-MM-DD)
     */
    groupedMessages: (state) => {
      const conversation = state.conversations.find(
        (c) => `${c.userId}-${c.itemId}` === state.selectedConversationKey,
      )

      if (!conversation || !conversation.messages || conversation.messages.length === 0) return {}

      // Sort messages chronologically first
      const sortedMessages = [...conversation.messages].sort(
        (a: Message, b: Message) =>
          new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime(),
      )

      const groups: Record<string, Message[]> = {}
      sortedMessages.forEach((message) => {
        const dateKey = message.timestamp.slice(0, 10)
        if (!groups[dateKey]) {
          groups[dateKey] = []
        }
        groups[dateKey].push(message)
      })

      // Sort date keys so latest day is first
      const sortedKeys = Object.keys(groups).sort(
        (a, b) => new Date(a).getTime() - new Date(b).getTime(),
      )

      // Build the final grouped object in sorted order
      const result: Record<string, Message[]> = {}
      sortedKeys.forEach((key) => {
        result[key] = groups[key]
      })
      return result
    },

    /**
     * Filters conversations based on search query
     * Text to search for in usernames or message contents
     *  Filtered list of conversations
     */
    filteredConversations: (state) => (searchQuery: string) => {
      if (!searchQuery.trim()) {
        return state.conversations
      }

      const query = searchQuery.toLowerCase().trim()
      return state.conversations.filter(
        (conversation) =>
          conversation.userName.toLowerCase().includes(query) ||
          conversation.lastMessage?.content.toLowerCase().includes(query),
      )
    },

    /**
     * Determines if data should be refreshed based on cache expiration
     * @returns boolean Whether data should be refreshed
     */
    shouldRefreshData: (state) => {
      if (!state.lastFetchTime) return true

      const now = new Date()
      const diff = (now.getTime() - state.lastFetchTime.getTime()) / (1000 * 60) // diff in minutes
      return diff > state.cacheExpirationTime
    },

    /**
     * Checks if a user is typing in the current conversation
     * @returns boolean Whether a user is typing in the selected conversation
     */
    isUserTypingInConversation: (state) => {
      if (!state.selectedConversationKey) return false

      const parts = state.selectedConversationKey.split('-')
      if (parts.length !== 2) return false

      const userId = parseInt(parts[0])
      const itemId = parseInt(parts[1])

      const key = `${userId}-${itemId}`
      const typingInfo = state.typingUsers[key]

      if (!typingInfo) return false

      // Check if typing status is recent (within last 5 seconds)
      return Date.now() - typingInfo.timestamp < 5000
    },
  },

  actions: {
    /**
     * Loads messages for a specific conversation with pagination
     * @param userId - ID of the conversation user
     * @param itemId - ID of the item associated with the conversation
     * @param page - Page number to load
     * @returns Void
     */
    async loadMessagesForConversation(userId: number, itemId: number, page = 1) {
      this.isLoading = true

      try {
        const response = await messageService.getMessages(
          userId,
          itemId,
          page,
          this.messagesPerPage,
        )

        const conversation = this.findConversation(userId, itemId)
        if (!conversation) return

        // Get current user ID for isSentByMe comparison
        const authStore = useAuthStore()
        const currentUserId = authStore.user?.id

        // Process messages to set isSentByMe flag
        const processedMessages = response.messages.map(msg => ({
          ...msg,
          isSentByMe: Number(msg.senderId) === Number(currentUserId)
        }))

        if (page === 1) {
          // First page - replace messages
          conversation.messages = processedMessages
        } else {
          // Additional pages - prepend older messages
          conversation.messages = [...processedMessages, ...conversation.messages]
        }

        this.hasMoreMessages = response.totalPages > page
        this.currentPage = page
      } catch (error) {
        console.error('Error loading paginated messages:', error)
      } finally {
        this.isLoading = false
      }
    },

    /**
     * Loads the next page of messages for the selected conversation
     */
    loadMoreMessages() {
      if (!this.hasMoreMessages || this.isLoading) return

      const conversation = this.selectedConversation
      if (!conversation) return

      this.loadMessagesForConversation(
        conversation.userId,
        conversation.itemId || 0,
        this.currentPage + 1,
      )
    },

    /**
     * Fetches all conversations for the current user
     */
    async fetchConversations(forceRefresh = false) {
      // If data is fresh enough and not forced refresh, use cache
      if (!forceRefresh && !this.shouldRefreshData && this.conversations.length > 0) {
        return this.conversations
      }

      this.isLoading = true
      this.error = null

      try {
        const authStore = useAuthStore()
        if (!authStore.isAuthenticated) {
          this.error = 'Please log in to view messages'
          this.isLoading = false
          return []
        }

        // Only fetch conversation metadata, not full message content
        const conversationMetadata = await messageService.getConversationsList()

        // Create conversation objects with empty message arrays
        this.conversations = conversationMetadata.map((metadata: any) => ({
          userId: metadata.userId,
          userName: metadata.userName,
          itemId: metadata.itemId,
          lastMessage: metadata.lastMessage,
          unreadCount: metadata.unreadCount || 0,
          messages: [], // Start with empty array
          conversationKey: `${metadata.userId}-${metadata.itemId}`,
        }))

        // Sort conversations by most recent message first
        this.conversations.sort((a, b) => {
          const timeA = a.lastMessage ? new Date(a.lastMessage.timestamp).getTime() : 0
          const timeB = b.lastMessage ? new Date(b.lastMessage.timestamp).getTime() : 0
          return timeB - timeA
        })

        this.lastFetchTime = new Date()
        this.isLoading = false
        return this.conversations
      } catch (error: any) {
        console.error('Error fetching conversations:', error)
        this.error = error.message || 'Failed to load messages'
        this.isLoading = false
        return []
      }
    },

    /**
     * Selects a conversation and loads its messages
     * @param userId - ID of the conversation user
     * @param itemId - ID of the item associated with the conversation
     * @returns Conversation The selected conversation
     */
    selectConversation(userId: number, itemId: number) {
      this.selectedConversationKey = `${userId}-${itemId}`
      this.currentPage = 1 // Reset pagination when selecting a conversation

      // Find the conversation
      const conversation = this.conversations.find(
        (c) => c.userId === userId && c.itemId === itemId,
      )

      if (conversation) {
        this.markConversationAsRead(conversation)

        // Load first page of messages
        this.loadMessagesForConversation(userId, itemId, 1)
      }

      return conversation
    },

    /**
     * Sends a message to another user
     * @param receiverId - ID of the message recipient
     * @param content - Message content
     * @param itemId - ID of the item associated with the conversation
     * @returns Message The sent message or null if content is empty
     */
    async sendMessage(receiverId: number, content: string, itemId: number) {
      if (!content.trim()) return null

      // Determine the conversation key
      const conversationKey = `${receiverId}-${itemId}`
      const authStore = useAuthStore()
      const currentUserId = authStore.user?.id

      try {
        // Create temporary message for UI
        const tempMessage = {
          id: Date.now(),
          senderId: currentUserId || 0,
          receiverId: receiverId,
          senderName: 'Me',
          receiverName: '',
          content: content.trim(),
          timestamp: new Date().toISOString(),
          read: false,
          isSentByMe: true,
          itemId: itemId,
        }

        // Find or create conversation based on both user and item
        let existingConversation = this.conversations.find(
          (c) => c.userId === receiverId && c.itemId === itemId,
        )

        if (!existingConversation) {
          // Create new conversation if none exists for this user+item combination
          const newConversation = {
            userId: receiverId,
            userName: '', // Will be updated when we have more info
            messages: [tempMessage],
            unreadCount: 0,
            lastMessage: tempMessage,
            itemId: itemId,
            conversationKey: conversationKey,
          }

          this.conversations.push(newConversation)
          this.selectedConversationKey = conversationKey
        } else {
          // Add to existing conversation
          existingConversation.messages.push(tempMessage)
          existingConversation.lastMessage = tempMessage

          // Move this conversation to the top of the list
          const conversationIndex = this.conversations.findIndex(
            (c) => c.userId === receiverId && c.itemId === itemId,
          )
          if (conversationIndex > 0) {
            const conversation = this.conversations.splice(conversationIndex, 1)[0]
            this.conversations.unshift(conversation)
          }
        }

        // Clear typing indicator when sending message
        this.setTypingStatus(receiverId, itemId, false)

        let sentViaWebSocket = socketService.isConnected()
        if (sentViaWebSocket) {
          sentViaWebSocket = socketService.sendMessage(receiverId, content, itemId)
        }

        // If WebSocket fails or isn't connected, fall back to REST API
        if (!sentViaWebSocket) {
          const sentMessage = await messageService.sendMessage(receiverId, content, itemId)

          // Send notification to the recipient (only needed for REST fallback)
          try {
            const senderName = authStore.user
              ? `${authStore.user.firstname} ${authStore.user.lastname}`
              : 'Someone'
            await notificationService.sendMessageNotification(receiverId, senderName)
          } catch (notificationError) {
            console.error('Failed to send notification:', notificationError)
          }

          return sentMessage
        }

        return tempMessage
      } catch (error: any) {
        console.error('Error sending message:', error)
        throw new Error('Failed to send message. Please try again.')
      }
    },

    /**
     * Marks all messages in a conversation as read
     * @param conversation - The conversation to mark as read
     */
    async markConversationAsRead(conversation: Conversation) {
      if (!conversation) return

      // Filter messages that are not sent by the current user and are not marked as read
      const unreadMessages = conversation.messages.filter((msg) => !msg.isSentByMe && !msg.read)

      // For each unread message, update read status
      for (const msg of unreadMessages) {
        try {
          console.log(`Attempting to mark message ${msg.id} as read`)

          // Try to mark as read via WebSocket first if connected
          if (socketService.isConnected()) {
            console.log(`Using WebSocket to mark message ${msg.id} as read`)
            await socketService.initialize()

            socketService.markMessageAsRead(msg.id)
            // Update UI immediately (WebSocket will confirm later)
            msg.read = true
          } else {
            console.log(`Using REST API to mark message ${msg.id} as read`)

            // Fall back to REST API
            await messageService.markAsRead(msg.id)
            msg.read = true
          }
        } catch (error: any) {
          console.error(`Failed to mark message ${msg.id} as read:`, error)
        }
      }

      // Reset the unread count locally
      conversation.unreadCount = 0
    },

    /**
     * Adds a message received from WebSocket or push notification to the store
     * @param message - The message to add
     */
    addMessage(message: Message) {
      // Ensure it has the isSentByMe property
      const authStore = useAuthStore()
      const currentUserId = authStore.user?.id
      message.isSentByMe = String(message.senderId) == String(currentUserId)

      // For consistency, we always use the OTHER person's ID as the userId in the conversation
      const otherPersonId = message.isSentByMe ? message.receiverId : message.senderId
      const conversationKey = `${otherPersonId}-${message.itemId}`

      let conversation = this.conversations.find(
        (c) => `${c.userId}-${c.itemId}` === conversationKey,
      )

      if (!conversation) {
        // Create a new conversation if one doesn't exist
        let userName = message.isSentByMe
          ? (message as any).receiverName || 'Unknown Receiver'
          : (message as any).senderName || 'Unknown User'

        conversation = {
          userId: otherPersonId,
          userName: userName,
          messages: [],
          unreadCount: 0,
          itemId: message.itemId,
          conversationKey: conversationKey,
        }
        this.conversations.push(conversation)
      }

      // Check if this message is a duplicate (similar content, timestamp within 5 seconds)
      const isDuplicate = conversation.messages.some((existingMsg) => {
        if (existingMsg.content !== message.content) return false

        // Check if timestamps are within 5 seconds of each other
        const existingTime = new Date(existingMsg.timestamp).getTime()
        const newTime = new Date(message.timestamp).getTime()
        return Math.abs(existingTime - newTime) < 5000
      })

      // Only add the message if it's not a duplicate
      if (!isDuplicate) {
        // Add the message
        conversation.messages.push(message)
        conversation.lastMessage = message

        // Update unread count if message is from another user
        if (!message.isSentByMe) {
          conversation.unreadCount++
        }

        // Move this conversation to the top
        const index = this.conversations.findIndex(
          (c) => `${c.userId}-${c.itemId}` === conversationKey,
        )
        if (index > 0) {
          const conv = this.conversations.splice(index, 1)[0]
          this.conversations.unshift(conv)
        }
      }
    },

    /**
     * Updates a message's properties
     * @param messageId - ID of the message to update
     * @param updates - Properties to update
     */
    updateMessage(messageId: number, updates: Partial<Message>) {
      this.conversations.forEach((conversation) => {
        const messageIndex = conversation.messages.findIndex((m) => m.id === messageId)
        if (messageIndex !== -1) {
          conversation.messages[messageIndex] = {
            ...conversation.messages[messageIndex],
            ...updates,
          }
        }
      })
    },

    /**
     * Finds a conversation by user ID and item ID
     * @param userId - ID of the conversation user
     * @param itemId - ID of the item associated with the conversation
     * @returns Conversation The matching conversation or undefined if not found
     */
    findConversation(userId: number, itemId: number) {
      return this.conversations.find((c) => c.userId === userId && c.itemId === itemId)
    },

    /**
     * Sets the typing status for a user in a conversation
     * @param userId - ID of the user typing
     * @param itemId - ID of the item associated with the conversation
     * @param isTyping - Whether the user is typing
     */
    setTypingStatus(userId: number, itemId: number, isTyping: boolean) {
      const key = `${userId}-${itemId}`

      if (isTyping) {
        this.typingUsers[key] = {
          userId,
          timestamp: Date.now(),
        }

        // Auto-clear typing status after 5 seconds of inactivity
        setTimeout(() => {
          const typingInfo = this.typingUsers[key]
          if (typingInfo && Date.now() - typingInfo.timestamp > 5000) {
            delete this.typingUsers[key]
          }
        }, 5000)
      } else {
        delete this.typingUsers[key]
      }
    },

    /**
     * Clears all store data (used during logout)
     */
    clearStore() {
      this.conversations = []
      this.selectedConversationKey = null
      this.lastFetchTime = null
      this.typingUsers = {}
    },
  },
})
