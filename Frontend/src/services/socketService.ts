// src/services/socketService.ts
import SockJS from 'sockjs-client'
import { Client, IMessage, Stomp, Frame } from '@stomp/stompjs'
import { useMessageStore } from '@/stores/messageStore'
import { useAuthStore } from '@/stores/auth'
import type { Message } from '@/types/types'

class SocketService {
    private stompClient: any = null // Using any to avoid type issues
    private connected = false
    private connecting = false
    private subscriptions: { [key: string]: any } = {}
    private reconnectTimer: number | null = null
    private reconnectAttempts = 0
    private maxReconnectAttempts = 5

    /**
     * Initialize WebSocket connection
     */
    async initialize() {
        if (this.connecting || this.connected) return

        const authStore = useAuthStore()
        if (!authStore.isAuthenticated || !authStore.user?.id) {
            console.warn('Cannot initialize WebSocket: User not authenticated')
            return
        }

        this.connecting = true

        try {
            // Create Stomp client over SockJS
            const baseUrl = import.meta.env.VITE_API_URL || 'http://localhost:8080';
            const wsUrl = `${baseUrl}/ws`;
            console.log('Connecting to WebSocket at:', wsUrl);

            // Use wsUrl here instead of baseUrl
            const socket = new SockJS(wsUrl);
            this.stompClient = Stomp.over(socket);
            this.stompClient.reconnect_delay = 5000; // 5 seconds delay between reconnection attempts


            // More verbose debug logging
            this.stompClient.debug = (msg: any) => {
                if (process.env.NODE_ENV === 'development') {
                    console.log('[STOMP DEBUG]:', msg);
                }
            };
            // Reduce debug logging
            this.stompClient.debug = process.env.NODE_ENV === 'development'
                ? console.log
                : () => {}

            // Connect with JWT authentication
            await new Promise<void>((resolve, reject) => {
                this.stompClient.connect(
                    {
                        Authorization: `Bearer ${authStore.token}`
                    },
                    (frame: Frame) => {
                        console.log('WebSocket connected with frame:', frame);
                        this.connected = true
                        this.connecting = false
                        this.reconnectAttempts = 0
                        this.subscribeToUserQueues()
                        resolve()
                    },
                    (error: any) => {
                        console.error('WebSocket connection error with details:', {
                            error,
                            errorMessage: error.headers?.message || 'Unknown reason',
                            authToken: authStore.token ? 'Token present (not shown)' : 'No token'
                        });                        this.connected = false
                        this.connecting = false
                        reject(error)
                        this.attemptReconnect()
                    }
                )
            })
        } catch (error) {
            console.error('WebSocket connection error details:', {
                error,
                url: `${import.meta.env.VITE_API_URL}/ws`,
                authStatus: !!authStore.token
            });      this.connected = false
            this.connecting = false
            this.attemptReconnect()
        }
    }

    /**
     * Subscribe to user-specific message queues
     */
    private subscribeToUserQueues() {
        if (!this.stompClient || !this.connected) return

        const authStore = useAuthStore()
        const messageStore = useMessageStore()
        const userEmail = authStore.user?.email

        if (!userEmail) return

        // Subscribe to messages queue
        this.subscriptions.messages = this.stompClient.subscribe(
            `/user/${userEmail}/queue/messages`,
            (message: IMessage) => {
                try {
                    const messageData: Message = JSON.parse(message.body)
                    console.log('Received message via WebSocket:', messageData)

                    // Process message for store
                    const processedMessage: Message = {
                        ...messageData,
                        isSentByMe: messageData.senderId === authStore.user?.id
                    }

                    // Add message to store
                    messageStore.addMessage(processedMessage)

                    // Play notification sound if it's a received message
                    if (!processedMessage.isSentByMe) {
                        this.playNotificationSound()
                    }
                } catch (error) {
                    console.error('Error processing message:', error)
                }
            }
        )

        // Subscribe to typing status
        this.subscriptions.typing = this.stompClient.subscribe(
            `/user/${userEmail}/queue/typing`,
            (message: IMessage) => {
                try {
                    const typingData = JSON.parse(message.body)
                    console.log('Typing status received:', typingData)

                    messageStore.setTypingStatus(
                        typingData.senderId,
                        typingData.itemId,
                        typingData.typing
                    )
                } catch (error) {
                    console.error('Error processing typing status:', error)
                }
            }
        )

        // Subscribe to read receipts
        this.subscriptions.read = this.stompClient.subscribe(
            `/user/${userEmail}/queue/read-receipts`,
            (message: IMessage) => {
                try {
                    const readData = JSON.parse(message.body)
                    console.log('Read receipt received:', readData)

                    messageStore.updateMessage(readData.messageId, { read: true })
                } catch (error) {
                    console.error('Error processing read receipt:', error)
                }
            }
        )
    }

    /**
     * Send a message via WebSocket
     */
    sendMessage(receiverId: number, content: string, itemId: number) {
        if (!this.stompClient || !this.connected) {
            console.warn('Cannot send message: WebSocket not connected. Status:', {
                client: !!this.stompClient,
                connected: this.connected
            });
            return false;
        }

        const authStore = useAuthStore()
        if (!authStore.user?.id) return false

        try {
            const message = {
                senderId: authStore.user.id,
                receiverId: receiverId,
                content: content,
                itemId: itemId
            }
            const destination = '/app/chat.sendMessage';
            console.log(`Sending message to ${destination}:`, message);

            this.stompClient.send(
                '/app/chat.sendMessage',
                {},
                JSON.stringify(message)
            );

            return true
        } catch (error) {
            console.error('Error sending message via WebSocket:', error, {
                destination: '/app/chat.sendMessage',
                message: { receiverId, content, itemId }
            });      return false
        }
    }

    /**
     * Send typing status
     */
    sendTypingStatus(receiverId: number, itemId: number, isTyping: boolean) {
        if (!this.stompClient || !this.connected) return

        const authStore = useAuthStore()
        if (!authStore.user?.id) return

        try {
            const typingStatus = {
                senderId: authStore.user.id,
                receiverId: receiverId,
                itemId: itemId,
                typing: isTyping
            }

            this.stompClient.send(
                '/app/chat.typing',
                {},
                JSON.stringify(typingStatus)
            );
        } catch (error) {
            console.error('Error sending typing status:', error)
        }
    }

    /**
     * Mark message as read
     */
    markMessageAsRead(messageId: number) {
        if (!this.stompClient || !this.connected) return

        const authStore = useAuthStore()
        if (!authStore.user?.id) return

        try {
            const readReceipt = {
                messageId: messageId,
                readerId: authStore.user.id
            }

            this.stompClient.send(
                '/app/chat.read',
                {},
                JSON.stringify(readReceipt)
            );
        } catch (error) {
            console.error('Error sending read receipt:', error)
        }
    }

    /**
     * Disconnect WebSocket
     */
    disconnect() {
        // Clear all subscriptions
        Object.values(this.subscriptions).forEach(subscription => {
            if (subscription && typeof subscription.unsubscribe === 'function') {
                subscription.unsubscribe()
            }
        })
        this.subscriptions = {}

        // Disconnect client
        if (this.stompClient) {
            this.stompClient.disconnect()
            this.stompClient = null
        }

        // Clear reconnect timer
        if (this.reconnectTimer) {
            window.clearTimeout(this.reconnectTimer)
            this.reconnectTimer = null
        }

        this.connected = false
        this.connecting = false
        console.log('WebSocket disconnected')
    }

    /**
     * Attempt to reconnect
     */
    private attemptReconnect() {
        if (this.reconnectTimer || this.reconnectAttempts >= this.maxReconnectAttempts) return

        this.reconnectAttempts++
        console.log(`Attempting to reconnect (${this.reconnectAttempts}/${this.maxReconnectAttempts})...`)

        // Exponential backoff
        const delay = Math.min(30000, 1000 * Math.pow(2, this.reconnectAttempts))

        this.reconnectTimer = window.setTimeout(() => {
            this.reconnectTimer = null
            this.initialize()
        }, delay)
    }

    /**
     * Play notification sound
     */
    private playNotificationSound() {
        try {
            const audio = new Audio('/assets/sounds/notification.mp3')
            audio.volume = 0.5
            audio.play().catch(e => {
                // Browser might block autoplay
                console.log('Could not play notification sound:', e)
            })
        } catch (error) {
            console.error('Error playing notification sound:', error)
        }
    }

    /**
     * Check if connected
     */
    isConnected() {
        return this.connected
    }
}

export default new SocketService()
