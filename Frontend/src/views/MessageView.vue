<template>
  <div class="messages-page">
    <!-- Sidebar with conversation list -->
    <div class="conversations-sidebar">
      <div class="sidebar-header">
        <h1>{{ t('messages.title') }}</h1>
      </div>

      <div class="search-container">
        <div class="search-input-wrapper">
          <Search />
          <input
            type="text"
            v-model="searchQuery"
            :placeholder="t('messages.searchConversations')"
            class="search-input"
          />
        </div>
      </div>

      <div class="conversations-list" v-if="!isLoading">
        <div
          v-for="conversation in filteredConversations"
          :key="`${conversation.userId}-${conversation.itemId}`"
          class="conversation-item"
          :class="{
            selected:
              selectedConversation?.userId === conversation.userId &&
              selectedConversation?.itemId === conversation.itemId,
          }"
          @click="selectConversation(conversation)"
        >
          <div class="avatar" :style="getAvatarColor(conversation.userName)">
            {{ conversation.userName.charAt(0).toUpperCase() }}
          </div>
          <div class="conversation-preview">
            <div class="conversation-header">
              <h3 class="conversation-name">{{ conversation.userName }}</h3>
              <span class="conversation-time" v-if="conversation.lastMessage">
                {{ formatTimeShort(conversation.lastMessage.timestamp) }}
              </span>
            </div>
            <div class="conversation-snippet">
              <p>{{ conversation.lastMessage?.content || t('messages.noMessages') }}</p>
              <div class="unread-badge" v-if="conversation.unreadCount > 0">
                {{ conversation.unreadCount }}
              </div>
            </div>
          </div>
        </div>

        <div class="empty-state" v-if="filteredConversations.length === 0">
          <p>{{ t('messages.noConversationsFound') }}</p>
        </div>
      </div>

      <div class="loading-state" v-else>
        <div class="spinner"></div>
        <p>{{ t('messages.loadingConversations') }}</p>
      </div>
    </div>

    <!-- Main message area - only show when conversation is selected -->
    <div class="message-container" v-if="selectedConversation">
      <!-- Message header with item and seller info -->
      <div class="message-header">
        <!-- Item being discussed - Moved to top for prominence -->
        <div v-if="item" class="item-preview" @click="viewItemDetails()">
          <div class="item-status" :class="getItemStatusClass(item)">
            {{ getItemStatusText(item) }}
          </div>
          <div class="item-image-container">
            <img :src="currentItemImage" alt="Item" class="item-image" />
          </div>
          <div class="item-info">
            <h3>{{ item.name }}</h3>
            <p class="item-price">{{ formatPrice(item.price) }} kr</p>
            <p class="item-category" v-if="item.category">{{ item.category.name }}</p>
            <p class="item-location" v-if="item.location">
              <MapPin />
              {{ item.location.city }}
            </p>
          </div>
          <ChevronRight class="item-chevron" />
        </div>
        <div class="seller-info">
          <div class="avatar" :style="getAvatarColor(selectedConversation.userName)">
            {{ selectedConversation.userName.charAt(0).toUpperCase() }}
          </div>
          <div class="seller-details">
            <h2>{{ selectedConversation.userName }}</h2>
            <p class="response-time">
              <Clock />
              {{ t('messages.responseTime') }}
            </p>
          </div>
        </div>
      </div>

      <!-- Message list -->
      <div class="message-list" ref="messageList">
        <div v-if="isLoading" class="loading-messages">
          <div class="spinner"></div>
          <p>{{ t('messages.loading') }}</p>
        </div>

        <div v-else-if="error" class="error-state">
          <div class="error-icon">!</div>
          <p>{{ error }}</p>
          <button @click="fetchConversations" class="retry-button">
            {{ t('messages.retry') }}
          </button>
        </div>

        <template v-else-if="selectedConversation?.messages.length > 0">
          <!-- Loop through dates -->
          <template v-for="date in Object.keys(groupedMessages)" :key="date">
            <!-- Date separator with simple date display -->
            <div class="date-separator">
              <span>{{ formatSimpleDate(date) }}</span>
            </div>

            <!-- All messages for this date -->
            <template v-for="(message, index) in groupedMessages[date]" :key="message.id">
              <div
                class="message"
                :class="{
                  'message-sent': message.isSentByMe,
                  'message-received': !message.isSentByMe,
                  'first-in-group': isFirstInGroup(message, index, groupedMessages[date]),
                  'last-in-group': isLastInGroup(message, index, groupedMessages[date]),
                }"
              >
                <div
                  class="avatar"
                  v-if="
                    !message.isSentByMe && isFirstInGroup(message, index, groupedMessages[date])
                  "
                  :style="getAvatarColor(selectedConversation.userName)"
                >
                  {{ selectedConversation.userName.charAt(0).toUpperCase() }}
                </div>
                <div v-else-if="!message.isSentByMe" class="avatar-placeholder"></div>

                <div class="message-bubble">
                  <div class="message-content">{{ message.content }}</div>
                  <div class="message-timestamp" :class="{ 'timestamp-sent': message.isSentByMe }">
                    {{ formatTime(message.timestamp) }}
                    <span v-if="message.isSentByMe" class="message-status">
                      <component :is="message.read ? CheckCheck : Check" />
                    </span>
                  </div>
                </div>
              </div>
            </template>
          </template>

          <!-- Typing indicator -->
          <div v-if="isTyping" class="typing-indicator">
            <div class="typing-bubble">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </template>
      </div>

      <!-- Message input -->
      <div class="message-input-container">
        <div class="message-input-wrapper">
          <textarea
            v-model="newMessage"
            :placeholder="t('messages.typeMessage')"
            @keydown.enter.exact.prevent="sendMessage"
            rows="1"
            ref="messageInput"
            @input="adjustTextareaHeight"
          ></textarea>
          <div class="attachment-options">
            <button class="attach-button" title="Attach image">
              <Image />
            </button>
          </div>
          <div>
            <button
              class="send-button"
              :class="{ 'send-active': newMessage.trim().length > 0 }"
              @click="sendMessage"
              :disabled="!newMessage.trim()"
            >
              <Send />
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Empty state when no conversation is selected -->
    <div class="empty-conversation-state" v-else>
      <div class="empty-illustration">
        <MessageSquareMore />
      </div>
      <h2>{{ t('messages.selectConversation') }}</h2>
      <p>{{ t('messages.chooseFromSidebar') }}</p>
    </div>
  </div>
</template>
<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useMessageStore } from '@/stores/messageStore'
import { useI18n } from 'vue-i18n'
import { itemService } from '@/services/item/itemService'
import messageService from '@/services/message/messageService'
import socketService from '@/services/message/socketService.ts'
import { debounce } from 'lodash'
import type { Conversation, Item, Message } from '@/types/types'
import { useImageStore } from '@/stores/imageStore'
import {
  Check,
  CheckCheck,
  ChevronRight,
  Clock,
  Image,
  MapPin,
  MessageSquareMore,
  Search,
  Send,
} from 'lucide-vue-next'

const { t } = useI18n()

// Store and route setup
const authStore = useAuthStore()
const messageStore = useMessageStore()
const route = useRoute()
const router = useRouter()
const imageStore = useImageStore()

// Data
const searchQuery = ref('')
const newMessage = ref('')
const item = ref<Item | null>(null)
const localError = ref<string | null>(null) // Using a local error state
const messageInput = ref<HTMLTextAreaElement | null>(null)
const messageList = ref<HTMLDivElement | null>(null)
const observer = ref<IntersectionObserver | null>(null)
const loadingMoreMessages = ref(false)
const loadingTrigger = ref<HTMLDivElement | null>(null)

// Computed properties from the store
const isLoading = computed(() => messageStore.isLoading)
const error = computed(() => messageStore.error || localError.value)
const conversations = computed(() => messageStore.conversations)
const selectedConversation = computed(() => messageStore.selectedConversation)
const groupedMessages = computed(() => messageStore.groupedMessages)
const filteredConversations = computed(() => messageStore.filteredConversations(searchQuery.value))

const currentUserId = computed(() => authStore.user?.id)
const isTyping = computed(() => messageStore.isUserTypingInConversation)

const currentItemImage = computed(() => {
  if (!item.value || !item.value.id) return '/placeholder-image.jpg'

  const image = imageStore.getImageByItemId(item.value.id) as any
  return image ? `data:${image.fileType};base64,${image.data}` : '/placeholder-image.jpg'
})

// Adding the missing fetchConversations method
const fetchConversations = async () => {
  try {
    await messageStore.fetchConversations(true) // force refresh
  } catch (error: any) {
    console.error('Error fetching conversations:', error)
    localError.value = error.message || 'Failed to load conversations'
  }
}

// Consistent avatar colors with better text contrast
const getAvatarColor = (name: string) => {
  // Colors that provide good contrast with white text
  const colors = [
    '#1877F2',
    '#2E7D32',
    '#D84315',
    '#AD1457',
    '#6A1B9A',
    '#4527A0',
    '#283593',
    '#0277BD',
    '#00695C',
    '#BF360C',
  ]

  // Generate a consistent index from the name
  let hash = 0
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash)
  }

  const index = Math.abs(hash) % colors.length
  return { backgroundColor: colors[index] }
}

// Format price with space as thousand separator
const formatPrice = (price: number) => {
  return price.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ' ')
}

// Get item status
const getItemStatusClass = (item: Item) => {
  if (item.status.toLowerCase() === 'sold') return 'status-sold'
  if (item.status.toLowerCase() === 'reserved') return 'status-reserved'
  return 'status-available'
}

const getItemStatusText = (item: Item) => {
  if (item.status.toLowerCase() === 'sold') return t('Sold')
  if (item.status.toLowerCase() === 'reserved') return t('Reserved')
  return t('Available')
}

// View item details
const viewItemDetails = () => {
  if (item.value?.id) {
    router.push(`/item/${item.value.id}`)
  }
}

// Function to select a conversation
const selectConversation = async (conversation: Conversation) => {
  console.log('Selecting conversation:', conversation)

  // Use the store action to select the conversation
  if (conversation.itemId !== undefined) {
    messageStore.selectConversation(conversation.userId, conversation.itemId)

    setTimeout(scrollToBottom, 100)

    // Try to fetch the associated item if we have an itemId
    if (conversation.itemId) {
      console.log('Found itemId in conversation, fetching item details:', conversation.itemId)
      await fetchItemDetails(conversation.itemId)
    } else {
      console.log('No itemId found in conversation:', conversation)
      item.value = null
    }
  } else {
    console.error('Conversation has undefined itemId:', conversation)
    localError.value = 'Invalid conversation data'
  }
}

// Fetch item details
const fetchItemDetails = async (itemId: number) => {
  console.log('Fetching item details for ID:', itemId)
  try {
    const fetchedItem = await itemService.getItemById(itemId)
    console.log('Successfully fetched item:', fetchedItem)

    item.value = fetchedItem

    // Log the item.value to ensure it's set correctly
    console.log('item.value after setting:', item.value)

    if (item.value && !item.value.location) {
      item.value.location = {
        id: 0,
        latitude: '',
        longitude: '',
        address: '',
        city: 'Oslo',
        areaCode: '',
        country: '',
      }
    }

    if (item.value && !item.value.category) {
      let categoryName = 'Annet'

      // Determine category based on item name if possible
      if (item.value.name) {
        const name = item.value.name.toLowerCase()
        if (name.includes('bok') || name.includes('book')) {
          categoryName = 'Bøker'
        } else if (name.includes('ipad') || name.includes('phone') || name.includes('telefon')) {
          categoryName = 'Elektronikk'
        } else if (name.includes('sofa') || name.includes('bord') || name.includes('table')) {
          categoryName = 'Møbler'
        }
      }

      // Create category object
      item.value.category = {
        id: 0,
        name: categoryName,
        description: '',
        slug: '',
      }
    }
  } catch (error) {
    console.error('Error fetching item details:', error)
    item.value = null
  }
}

const initializeSellerConversation = async () => {
  console.log('Initializing seller conversation')
  if (route.query.userId && route.query.itemId) {
    const sellerId = Number(route.query.userId)
    console.log('Seller ID:', sellerId)
    const itemId = Number(route.query.itemId)

    try {
      // Check if conversation already exists
      const existingConversation = messageStore.findConversation(sellerId, itemId)

      if (existingConversation) {
        selectConversation(existingConversation)
      } else {
        // Fetch seller information
        const seller = await messageService.getUserById(sellerId)
        console.log('Seller data:', seller)

        // Create a new conversation object
        const newConversation: Conversation = {
          userId: sellerId,
          userName: `${seller.firstname} ${seller.lastname}`,
          messages: [],
          unreadCount: 0,
          itemId: itemId,
          conversationKey: `${sellerId}-${itemId}`,
        }

        // Add to conversations and select it
        conversations.value.push(newConversation)
        selectConversation(newConversation)
      }

      // Fetch item details
      if (itemId) {
        try {
          item.value = await itemService.getItemById(itemId)

          if (item.value?.name) {
            newMessage.value = `Hei! Jeg er interessert i "${item.value.name}". Er den fortsatt
          tilgjengelig?`
          } else {
            newMessage.value = 'Hei! Jeg er interessert i varen din. Er den fortsatt tilgjengelig?'
          }
        } catch (error: any) {
          console.error('Error fetching item:', error)
          newMessage.value = 'Hei! Jeg er interessert i varen din. Er den fortsatt tilgjengelig?'
        }
      }

      setTimeout(scrollToBottom, 100)
    } catch (error: any) {
      console.error('Error fetching seller/item:', error)
      localError.value = 'Failed to contact seller. Please try again later.'
    }
  }
}

// Message grouping logic
const isFirstInGroup = (message: Message, index: number, group: Message[]) => {
  if (index === 0) return true
  const prevMessage = group[index - 1]
  return (
    prevMessage.isSentByMe !== message.isSentByMe ||
    new Date(message.timestamp).getTime() - new Date(prevMessage.timestamp).getTime() >
      5 * 60 * 1000
  )
}

const isLastInGroup = (message: Message, index: number, group: Message[]) => {
  if (index === group.length - 1) return true
  const nextMessage = group[index + 1]
  return (
    nextMessage.isSentByMe !== message.isSentByMe ||
    new Date(nextMessage.timestamp).getTime() - new Date(message.timestamp).getTime() >
      5 * 60 * 1000
  )
}

// Time formatting
const formatTime = (timestamp: string) => {
  const date = new Date(timestamp)
  return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}

// Short time format for conversation list
const formatTimeShort = (timestamp: string) => {
  const date = new Date(timestamp)
  const now = new Date()

  // If today, show time
  if (date.toDateString() === now.toDateString()) {
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
  }

  // If this week, show day name
  const weekAgo = new Date()
  weekAgo.setDate(weekAgo.getDate() - 7)
  if (date > weekAgo) {
    return date.toLocaleDateString([], { weekday: 'short' })
  }

  // Otherwise show date
  return date.toLocaleDateString([], { month: 'short', day: 'numeric' })
}

// Create debounced function for typing status
const sendTypingStatus = debounce((isTyping: boolean) => {
  if (!selectedConversation.value || !item.value) return

  if (item.value.id) {
    // Add this null check
    socketService.sendTypingStatus(selectedConversation.value.userId, item.value.id, isTyping)
  }
}, 300)

// UI adjustments with typing status
const adjustTextareaHeight = () => {
  if (!messageInput.value) return

  messageInput.value.style.height = 'auto'
  messageInput.value.style.height = `${messageInput.value.scrollHeight}px`

  // Send typing indicator if message is not empty
  if (newMessage.value.trim()) {
    sendTypingStatus(true)
  } else {
    sendTypingStatus(false)
  }
}

const scrollToBottom = () => {
  if (messageList.value) {
    messageList.value.scrollTop = messageList.value.scrollHeight
  }
}

// Format simple date
const formatSimpleDate = (isoDateString: string | Date): string => {
  const dateObj = new Date(isoDateString)
  return dateObj.toLocaleDateString('nb-NO', {
    weekday: 'long',
    month: 'long',
    day: 'numeric',
  })
}

const initializeSelectedConversation = () => {
  // If there are conversations, select the first one
  if (conversations.value.length > 0 && !selectedConversation.value) {
    selectConversation(conversations.value[0])
  }
}

const sendMessage = async () => {
  console.log('Send button clicked, message:', newMessage.value)

  if (!newMessage.value.trim()) {
    console.log('Message empty, not sending')
    return
  }

  // Determine the receiver ID and item ID
  let receiverId
  let itemId = selectedConversation.value?.itemId

  if (route.query.userId) {
    // New conversation started from item page
    receiverId = Number(route.query.userId)
    if (route.query.itemId) {
      itemId = Number(route.query.itemId)
    }
  } else if (selectedConversation.value) {
    // Existing conversation
    receiverId = selectedConversation.value.userId
  } else {
    console.log('Cannot determine recipient')
    localError.value = 'Unable to determine recipient. Please try again.'
    return
  }

  // Apply the ID fix for user 1
  const adjustedReceiverId = receiverId === 1 ? 2 : receiverId
  console.log(`Determined receiverId: ${adjustedReceiverId}, itemId: ${itemId}`)

  if (!itemId) {
    console.error('No item ID available for this conversation')
    localError.value = 'Unable to send message: missing item information.'
    return
  }

  // Get message content and clear input
  const messageContent = newMessage.value.trim()
  newMessage.value = ''

  // Stop typing indicator
  sendTypingStatus(false)

  try {
    // Use the store to send the message
    await messageStore.sendMessage(adjustedReceiverId, messageContent, itemId)

    // Scroll to bottom
    setTimeout(scrollToBottom, 50)
  } catch (error: any) {
    console.error('Error sending message:', error)
    localError.value = 'Failed to send message. Please try again.'
  }
}

// Improved infinite scroll setup
const setupInfiniteScroll = () => {
  if (!messageList.value) return

  // Create loading trigger element for infinite scroll
  const triggerElement = document.createElement('div')
  triggerElement.className = 'loading-trigger'
  triggerElement.style.height = '10px'
  triggerElement.style.width = '100%'
  triggerElement.style.opacity = '0'

  // Store reference to the trigger element
  loadingTrigger.value = triggerElement

  // Add it to the top of the message list
  if (messageList.value.firstChild) {
    messageList.value.insertBefore(triggerElement, messageList.value.firstChild)
  } else {
    messageList.value.appendChild(triggerElement)
  }

  // Create and configure the intersection observer
  observer.value = new IntersectionObserver(
    async (entries) => {
      const entry = entries[0]

      if (entry.isIntersecting && !loadingMoreMessages.value && messageStore.hasMoreMessages) {
        console.log('Loading trigger is visible, loading more messages')
        loadingMoreMessages.value = true

        try {
          // Get current scroll position and height before loading more messages
          const scrollHeight = messageList.value?.scrollHeight || 0
          const scrollPosition = messageList.value?.scrollTop || 0

          // Load more messages
          await messageStore.loadMoreMessages()

          // After messages load, maintain scroll position to avoid jumping
          if (messageList.value) {
            const newScrollHeight = messageList.value.scrollHeight
            const heightDifference = newScrollHeight - scrollHeight
            messageList.value.scrollTop = scrollPosition + heightDifference
          }
        } catch (error) {
          console.error('Error loading more messages:', error)
        } finally {
          loadingMoreMessages.value = false
        }
      }
    },
    {
      // Use more sensitive threshold to trigger earlier
      threshold: 0.1,
      // Use the message list as the root
      root: messageList.value,
    },
  )

  // Start observing the trigger element
  observer.value.observe(triggerElement)
}

// Watch for changes to the selected conversation to update infinite scroll
watch(selectedConversation, () => {
  // Reset and re-setup infinite scroll when conversation changes
  if (observer.value && loadingTrigger.value) {
    observer.value.unobserve(loadingTrigger.value)
    observer.value.disconnect()

    // Small delay to ensure DOM is updated
    setTimeout(() => {
      setupInfiniteScroll()
    }, 100)
  }
})

// Fixed onMounted section
onMounted(async () => {
  try {
    if (!authStore.token) {
      await authStore.fetchUserProfile() // Ensure user profile is fetched
    }

    if (authStore.token && authStore.isAuthenticated) {
      try {
        // Initialize WebSocket connection
        await socketService.initialize()
        await messageStore.fetchConversations()

        // Setup infinite scroll after messages are loaded
        setTimeout(() => {
          setupInfiniteScroll()
        }, 200)
      } catch (error: any) {
        console.error('Error fetching conversations:', error)
        localError.value = error.message || 'Failed to load conversations'
      }

      // Check if we're coming from an item view to contact a seller
      if (route.query.userId && route.query.itemId) {
        try {
          await initializeSellerConversation()
        } catch (error: any) {
          console.error('Error initializing seller conversation:', error)
          localError.value = 'Failed to initialize conversation'
        }
      } else {
        // Only initialize a selected conversation if we're not contacting a seller
        initializeSelectedConversation()
      }
    } else {
      localError.value = 'You must be logged in to view messages'
      await router.push('/login')
    }
  } catch (error: any) {
    console.error('Error in onMounted:', error)
    localError.value = 'An error occurred while loading messages'
  }
})

// Disconnect WebSocket when component is unmounted
onUnmounted(() => {
  if (observer.value) {
    observer.value.disconnect()
  }

  // Clear typing status before disconnecting
  if (selectedConversation.value && item.value) {
    sendTypingStatus(false)
  }

  socketService.disconnect()
})

// Watch for route changes to handle navigation between conversations
watch(
  () => route.params.conversationId,
  (newConversationId) => {
    if (newConversationId && conversations.value.length > 0) {
      const conversationId = Number(newConversationId)
      const targetConversation = conversations.value.find((c) => c.userId === conversationId)
      if (targetConversation) {
        selectConversation(targetConversation)
      }
    }
  },
)
</script>
<style scoped>
.messages-page {
  display: flex;
  height: calc(100vh - 80px);
  max-width: 1200px;
  margin: 0 auto;
  background-color: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

/* Sidebar styles */
.conversations-sidebar {
  width: 320px;
  border-right: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
  background-color: #f8f9fa;
}

.sidebar-header {
  padding: 16px;
  border-bottom: 1px solid #e0e0e0;
  background-color: #fff;
}

.sidebar-header h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.search-container {
  padding: 12px 16px;
  border-bottom: 1px solid #e0e0e0;
  background-color: #fff;
}

.search-input-wrapper {
  position: relative;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #888;
}

.search-input {
  width: 100%;
  padding: 10px 12px 10px 36px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #f5f5f5;
  font-size: 14px;
  transition: all 0.2s ease;
}

.search-input:focus {
  outline: none;
  border-color: #3498db;
  background-color: #fff;
  box-shadow: 0 0 0 2px rgba(3, 102, 214, 0.15);
}

.conversations-list {
  flex: 1;
  overflow-y: auto;
}

.conversation-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #eaeaea;
  cursor: pointer;
  transition: background-color 0.2s;
}

.conversation-item:hover {
  background-color: #f0f2f5;
}

.conversation-item.selected {
  background-color: #e7f3ff;
  border-left: 3px solid #3498db;
}

.conversation-preview {
  flex: 1;
  margin-left: 12px;
  overflow: hidden;
}

.conversation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2px;
}

.conversation-name {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #333;
}

.conversation-time {
  font-size: 12px;
  color: #666;
  white-space: nowrap;
}

.conversation-snippet {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.conversation-snippet p {
  margin: 0;
  font-size: 13px;
  color: #666;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 220px;
}

.unread-badge {
  background-color: #3498db;
  color: white;
  font-size: 12px;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 5px;
  font-weight: 600;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100px;
  color: #666;
  font-size: 14px;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100px;
  gap: 12px;
}

.spinner {
  width: 24px;
  height: 24px;
  border: 3px solid rgba(3, 102, 214, 0.2);
  border-radius: 50%;
  border-top-color: #3498db;
  animation: spin 1s ease-in-out infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* Empty conversation state */
.empty-conversation-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #555;
  padding: 20px;
  text-align: center;
  background-color: #f9f9fb;
}

.empty-illustration {
  font-size: 64px;
  color: #ccc;
  margin-bottom: 20px;
}

.empty-conversation-state h2 {
  margin: 0 0 12px 0;
  font-size: 22px;
  font-weight: 600;
}

.empty-conversation-state p {
  margin: 0;
  font-size: 15px;
  color: #777;
  max-width: 300px;
}

/* Main message container styles */
.message-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.message-header {
  padding: 16px;
  border-bottom: 1px solid #eaeaea;
  background-color: #fff;
}

.item-preview {
  display: flex;
  align-items: center;
  padding: 16px;
  background-color: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
  border: 1px solid #ddd;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  position: relative;
}

.item-preview:hover {
  border-color: #3498db;
  box-shadow: 0 2px 8px rgba(3, 102, 214, 0.15);
}

.item-image-container {
  width: 90px;
  height: 90px;
  margin-right: 16px;
  border-radius: 4px;
  overflow: hidden;
  background-color: #f0f2f5;
  flex-shrink: 0;
  position: relative;
}

.item-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.item-info h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  line-height: 1.3;
}

.item-price {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #3498db;
}

.item-category {
  margin: 0;
  font-size: 13px;
  color: #666;
}

.item-location {
  margin: 0;
  font-size: 13px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 4px;
}

.item-chevron {
  color: #3498db;
  margin-left: 12px;
  font-size: 16px;
}

.item-status {
  position: absolute;
  top: 7%;
  margin-left: 79%;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 17px;
  font-weight: 500;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  z-index: 1;
}

.status-available {
  background-color: #e3f2fd;
  color: #3498db;
}

.status-reserved {
  background-color: #fff3e0;
  color: #e65100;
}

.status-sold {
  background-color: #e8f5e9;
  color: #2e7d32;
}

.seller-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  margin-right: 12px;
  font-size: 18px;
  flex-shrink: 0;
}

.avatar-placeholder {
  width: 44px;
  margin-right: 12px;
}

.seller-details h2 {
  margin: 0 0 4px 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.response-time {
  margin: 0;
  font-size: 13px;
  color: #666;
  display: flex;
  align-items: center;
}

.response-time i {
  margin-right: 4px;
  font-size: 12px;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f7f9;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.date-separator {
  text-align: center;
  margin: 16px 0;
  position: relative;
}

.date-separator span {
  background-color: #e6e9ec;
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 12px;
  color: #555;
  display: inline-block;
}

.message {
  display: flex;
  align-items: flex-end;
  margin-bottom: 2px;
}

.message-sent {
  justify-content: flex-end;
}

.message-received {
  justify-content: flex-start;
}

.message-bubble {
  max-width: 70%;
  padding: 10px 16px;
  border-radius: 18px;
  position: relative;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.message-sent .message-bubble {
  background-color: #3498db;
  color: white;
  border-bottom-right-radius: 4px;
}

.message-received .message-bubble {
  background-color: #ffffff;
  color: #333;
  border-bottom-left-radius: 4px;
  border: 1px solid #eaeaea;
}

.first-in-group.message-sent .message-bubble {
  border-top-right-radius: 18px;
}

.first-in-group.message-received .message-bubble {
  border-top-left-radius: 18px;
}

.last-in-group.message-sent .message-bubble {
  border-bottom-right-radius: 18px;
}

.last-in-group.message-received .message-bubble {
  border-bottom-left-radius: 18px;
}

.message-content {
  font-size: 15px;
  line-height: 1.4;
  word-wrap: break-word;
}

.message-timestamp {
  font-size: 11px;
  color: #888;
  margin-top: 4px;
  text-align: left;
}

.timestamp-sent {
  color: rgba(255, 255, 255, 0.8);
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.message-status {
  margin-left: 4px;
}

.typing-indicator {
  display: flex;
  align-items: center;
  margin-top: 8px;
}

.typing-bubble {
  background-color: #e4e6eb;
  padding: 10px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.typing-bubble span {
  width: 8px;
  height: 8px;
  margin: 0 2px;
  background-color: #888;
  border-radius: 50%;
  animation: typing 1s infinite ease-in-out;
}

.typing-bubble span:nth-child(1) {
  animation-delay: 0s;
}

.typing-bubble span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-bubble span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%,
  100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-5px);
  }
}

.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  color: #d32f2f;
}

.error-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #ffebee;
  color: #d32f2f;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 12px;
}

.retry-button {
  margin-top: 12px;
  padding: 8px 16px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.2s;
}

.retry-button:hover {
  background-color: #7fc3f1;
  color: black;
}

/* Message input area */
.message-input-container {
  padding: 12px 16px;
  border-top: 1px solid #eaeaea;
  background-color: #fff;
}

.message-input-wrapper {
  display: flex;
  align-items: flex-end;
  background-color: #f5f7f9;
  border-radius: 24px;
  padding: 8px 16px;
  border: 1px solid #eaeaea;
}

.message-input-wrapper textarea {
  flex: 1;
  border: none;
  background: transparent;
  resize: none;
  font-size: 15px;
  font-family: 'Arial', sans-serif;
  line-height: 1.4;
  max-height: 120px;
  padding: 8px 0;
}

.message-input-wrapper textarea:focus {
  outline: none;
}

.attachment-options {
  display: flex;
  margin-right: 8px;
}

.attach-button {
  background: none;
  border: none;
  color: #666;
  cursor: pointer;
  padding: 6px;
  border-radius: 50%;
  transition: background-color 0.2s;
}

.attach-button:hover {
  background-color: #e4e6eb;
  color: #3498db;
}

.send-button {
  background: none;
  border: none;
  color: #ccc;
  cursor: default;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.send-active {
  background-color: #3498db;
  color: white;
  cursor: pointer;
}

.send-active:hover {
  background-color: #7fc3f1;
  color: black;
}

/* Responsive design */
@media (max-width: 768px) {
  .messages-page {
    flex-direction: column;
    height: 100vh;
  }

  .conversations-sidebar {
    width: 100%;
    height: 60px;
    flex-direction: row;
    overflow-x: auto;
    white-space: nowrap;
  }

  .sidebar-header,
  .search-container {
    display: none;
  }

  .conversations-list {
    display: flex;
    padding: 10px;
  }

  .conversation-item {
    flex-direction: column;
    width: 70px;
    height: 70px;
    border-bottom: none;
    padding: 8px;
  }

  .conversation-name {
    font-size: 12px;
  }

  .conversation-snippet,
  .conversation-time {
    display: none;
  }

  .message-container {
    flex: 1;
  }
}
</style>
