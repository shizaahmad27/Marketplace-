/**
 * @fileoverview Service for managing WebSocket connections, real-time messaging, and notifications.
 */

// src/services/socketService.ts
import SockJS from 'sockjs-client'
import Stomp from 'stompjs'
import { useMessageStore } from '@/stores/messageStore'
import { useAuthStore } from '@/stores/auth'
import { IMessage } from '@stomp/stompjs'

let stompClient: any = null
let connected = false
let subscriptions: any[] = []

/**
 * Service for handling real-time communication via WebSockets.
 * Manages connections, subscriptions, and message sending through STOMP protocol.
 */
const socketService = {
  /**
   * Initializes the WebSocket connection if not already connected.
   *
   * @returns Promise<void> A promise that resolves when initialization is complete
   */
  async initialize() {
    if (!connected) {
      console.log('Initializing WebSocket connection...')
      await this.connect()
    }
  },

  /**
   * Establishes a connection to the WebSocket server.
   * Includes authentication with JWT token if available.
   *
   * @returns Promise<boolean> A promise that resolves to true if connected successfully, false otherwise
   */
  connect() {
    return new Promise((resolve, reject) => {
      try {
        const wsUrl = 'http://localhost:8080/ws'
        console.log('Connecting to WebSocket URL:', wsUrl)

        // Create SockJS instance
        const socket = new SockJS(wsUrl)
        stompClient = Stomp.over(socket)

        // Get JWT token
        const authStore = useAuthStore()
        const token = authStore.token || localStorage.getItem('token')

        console.log('Token available for WebSocket:', token ? 'Yes' : 'No')

        // Create headers with JWT token
        const headers: Record<string, string> = {}
        if (token) {
          headers['Authorization'] = `Bearer ${token}`
          console.log('Adding Authorization header for WebSocket connection')
        }

        // Disable debug logging in production to avoid console spam
        if (process.env.NODE_ENV === 'production') {
          stompClient.debug = () => {}
        }

        stompClient.connect(
          headers,
          (frame: any) => {
            console.log('WebSocket Connected:', frame)
            connected = true
            this.subscribeToChannels()
            resolve(true)
          },
          (error: any) => {
            console.error('WebSocket Connection Error:', error)
            connected = false

            // For app to continue functioning with REST fallback
            resolve(false)
          },
        )
      } catch (error) {
        console.error('WebSocket Setup Error:', error)
        reject(error)
      }
    })
  },

  /**
   * Sets up subscriptions to all required channels for the current user.
   * Includes both user-specific queues and topic channels.
   */
  subscribeToChannels() {
    const messageStore = useMessageStore()
    const authStore = useAuthStore()
    const userEmail = authStore.user?.email

    if (!authStore.user?.id) {
      authStore.fetchUserProfile()
    }
    const currentUserId = authStore.user?.id


    console.log('User data for subscriptions:', { id: currentUserId, email: userEmail })

    if (!currentUserId) {
      console.error('Cannot subscribe to channels: User ID not available')
      return
    }

    try {
      // Subscribe to user-specific destinations
      if (userEmail) {
        // Subscribe to personal messages - make sure to properly handle the email format
        this.subscribeToUserQueue(userEmail, 'messages', (messageData) => {
          console.log('Personal message received:', messageData)
          messageStore.addMessage(messageData)
        })

        // Subscribe to typing status
        this.subscribeToUserQueue(userEmail, 'typing', (typingData) => {
          console.log('Typing status update:', typingData)
          messageStore.setTypingStatus(typingData.senderId, typingData.itemId, typingData.isTyping)
        })

        // Subscribe to read receipts
        this.subscribeToUserQueue(userEmail, 'read-receipts', (readReceipt) => {
          console.log('Read receipt received:', readReceipt)
          messageStore.updateMessage(readReceipt.messageId, { read: true })
        })
      }

      // Always subscribe to topic-based messages as a fallback
      this.subscribeToTopicChannels(currentUserId)
    } catch (error) {
      console.error('Error subscribing to channels:', error)
      // Ensure topic fallback works
      this.subscribeToTopicChannels(currentUserId)
    }
  },

  /**
   * Subscribes to a user-specific destination queue.
   *
   * @param email - The email of the current user
   * @param destination - The destination name to subscribe to
   * @param callback - The callback function to handle incoming messages
   * @returns Object The subscription object if successful, null otherwise
   */
  subscribeToUserQueue(email: string, destination: string, callback: (data: any) => void) {
    try {
      // Subscribe to user destination
      const subscription = stompClient.subscribe(
        `/user/${email}/queue/${destination}`,
        (message: IMessage) => {
          try {
            const data = JSON.parse(message.body)
            callback(data)
          } catch (error) {
            console.error(`Error processing ${destination}:`, error)
          }
        },
      )
      subscriptions.push(subscription)
      console.log(`Subscribed to ${destination}: /user/${email}/queue/${destination}`)
      return subscription
    } catch (error) {
      console.error(`Error subscribing to ${destination}:`, error)
      return null
    }
  },

  /**
   * Subscribes to public topic channels for fallback communication.
   *
   * @param currentUserId - The ID of the current user
   */
  subscribeToTopicChannels(currentUserId: number) {
    const messageStore = useMessageStore()

    try {
      // Subscribe to public messages channel
      const messageSub = stompClient.subscribe('/topic/messages', (message: IMessage) => {
        try {
          const messageData = JSON.parse(message.body)
          console.log('Topic message received:', messageData)

          // Only process messages relevant to this user
          if (messageData.senderId === currentUserId || messageData.receiverId === currentUserId) {
            messageStore.addMessage(messageData)
          }
        } catch (error) {
          console.error('Error processing topic message:', error)
        }
      })
      subscriptions.push(messageSub)
      console.log('Subscribed to topic: /topic/messages')

      // Subscribe to typing status channel
      const typingSub = stompClient.subscribe('/topic/typing', (message: IMessage) => {
        try {
          const typingData = JSON.parse(message.body)
          console.log('Topic typing status update:', typingData)

          // Only process if this message is for the current user
          if (typingData.receiverId === currentUserId) {
            messageStore.setTypingStatus(
              typingData.senderId,
              typingData.itemId,
              typingData.isTyping,
            )
          }
        } catch (error) {
          console.error('Error processing typing status:', error)
        }
      })
      subscriptions.push(typingSub)
      console.log('Subscribed to topic: /topic/typing')

      // Subscribe to read receipts
      const readSub = stompClient.subscribe('/topic/read-receipts', (message: IMessage) => {
        try {
          const readReceipt = JSON.parse(message.body)
          console.log('Topic read receipt received:', readReceipt)
          messageStore.updateMessage(readReceipt.messageId, { read: true })
        } catch (error) {
          console.error('Error processing read receipt:', error)
        }
      })
      subscriptions.push(readSub)
      console.log('Subscribed to topic: /topic/read-receipts')
    } catch (error) {
      console.error('Error subscribing to topic channels:', error)
    }
  },

  /**
   * Sends a message to another user via WebSocket.
   *
   * @param receiverId - The ID of the recipient
   * @param content - The message content
   * @param itemId - The ID of the item related to the message
   * @returns boolean True if the message was sent successfully, false otherwise
   */
  sendMessage(receiverId: number, content: string, itemId: number) {
    if (!this.isConnected()) {
      console.error('Cannot send message: WebSocket not connected')
      return false
    }

    const authStore = useAuthStore()
    const message = {
      senderId: authStore.user?.id,
      receiverId: receiverId,
      content: content,
      itemId: itemId,
      timestamp: new Date().toISOString(),
      read: false,
    }

    try {
      console.log('Sending message via WebSocket:', message)
      stompClient.send('/app/send', {}, JSON.stringify(message))
      return true
    } catch (error) {
      console.error('Error sending message via WebSocket:', error)
      return false
    }
  },

  /**
   * Sends typing status updates to another user.
   *
   * @param receiverId - The ID of the recipient
   * @param itemId - The ID of the item related to the conversation
   * @param isTyping - Whether the user is currently typing
   * @returns boolean True if the status was sent successfully, false otherwise
   */
  sendTypingStatus(receiverId: number, itemId: number, isTyping: boolean) {
    if (!this.isConnected()) {
      console.warn('Cannot send typing status: WebSocket not connected')
      return false
    }

    const authStore = useAuthStore()
    const status = {
      senderId: authStore.user?.id,
      receiverId: receiverId,
      itemId: itemId,
      isTyping: isTyping,
    }

    try {
      stompClient.send('/app/chat.typing', {}, JSON.stringify(status))
      return true
    } catch (error) {
      console.error('Error sending typing status:', error)
      return false
    }
  },

  /**
   * Marks a message as read and sends a read receipt.
   *
   * @param messageId - The ID of the message to mark as read
   * @returns boolean True if the read receipt was sent successfully, false otherwise
   */
  markMessageAsRead(messageId: number) {
    if (!this.isConnected()) {
      console.warn('Cannot mark as read: WebSocket not connected')
      return false
    }

    const authStore = useAuthStore()
    const readReceipt = {
      messageId: messageId,
      readerId: authStore.user?.id,
    }

    try {
      stompClient.send('/app/chat.read', {}, JSON.stringify(readReceipt))
      return true
    } catch (error) {
      console.error('Error sending read receipt:', error)
      return false
    }
  },

  /**
   * Disconnects from the WebSocket server and cleans up subscriptions.
   */
  disconnect() {
    if (stompClient && connected) {
      // Unsubscribe from all channels
      subscriptions.forEach((sub) => sub.unsubscribe())
      subscriptions = []

      stompClient.disconnect(() => {
        console.log('WebSocket Disconnected')
      })
      connected = false
    }
  },

  /**
   * Checks if the WebSocket connection is currently established.
   *
   * @returns boolean True if connected, false otherwise
   */
  isConnected() {
    return connected
  },
}

export default socketService
