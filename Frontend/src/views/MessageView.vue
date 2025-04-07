<template>
  <div class="messages-page">
    <!-- Sidebar with conversation list -->
    <div class="conversations-sidebar">
      <div class="sidebar-header">
        <h1>{{ t('messages.title') }}</h1>
      </div>

      <div class="search-container">
        <div class="search-input-wrapper">
          <i class="fas fa-search search-icon"></i>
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
          :class="{ selected: selectedConversation?.userId === conversation.userId && selectedConversation?.itemId === conversation.itemId }"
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
            <img :src="currentItemImage" alt="Item" class="item-image">

          </div>
          <div class="item-info">
            <h3>{{ item.name }}</h3>
            <p class="item-price">{{ formatPrice(item.price) }} kr</p>
            <p class="item-category" v-if="item.category">{{ item.category.name }}</p>
            <p class="item-location" v-if="item.location">
              <i class="fas fa-map-marker-alt"></i> {{ item.location.city }}
            </p>
          </div>
          <i class="fas fa-chevron-right item-chevron"></i>
        </div>
        <div class="seller-info">
          <div class="avatar" :style="getAvatarColor(selectedConversation.userName)">
            {{ selectedConversation.userName.charAt(0).toUpperCase() }}
          </div>
          <div class="seller-details">
            <h2>{{ selectedConversation.userName }}</h2>
            <p class="response-time">
              <i class="fas fa-clock"></i> {{ t('messages.responseTime') }}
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
                    !message.isSentByMe &&
                    isFirstInGroup(message, index, groupedMessages[date])
                  "
                  :style="getAvatarColor(selectedConversation.userName)"
                >
                  {{ selectedConversation.userName.charAt(0).toUpperCase() }}
                </div>
                <div
                  v-else-if="!message.isSentByMe"
                  class="avatar-placeholder"
                ></div>

                <div class="message-bubble">
                  <div class="message-content">{{ message.content }}</div>
                  <div class="message-timestamp" :class="{ 'timestamp-sent': message.isSentByMe }">
                    {{ formatTime(message.timestamp) }}
                    <span v-if="message.isSentByMe" class="message-status">
                      <i class="fas" :class="message.read ? 'fa-check-double' : 'fa-check'"></i>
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
              <i class="fas fa-image"></i>
            </button>
          </div>
          <div>
            <button
              class="send-button"
              :class="{ 'send-active': newMessage.trim().length > 0 }"
              @click="sendMessage"
              :disabled="!newMessage.trim()"
            >
              <i class="fas fa-paper-plane"></i>
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Empty state when no conversation is selected -->
    <div class="empty-conversation-state" v-else>
      <div class="empty-illustration">
        <i class="fas fa-comments"></i>
      </div>
      <h2>{{ t('messages.selectConversation') }}</h2>
      <p>{{ t('messages.chooseFromSidebar') }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useI18n } from 'vue-i18n'
import messageService from '@/services/message/messageService'
import {itemService} from '@/services/item/itemService'
import type { Conversation, Item, Message } from '@/types/types'
import { notificationService } from '@/services/notificationService'
import { useImageStore } from '@/stores/imageStore'

const { t } = useI18n()

// Store and route setup
const authStore = useAuthStore()
const route = useRoute()
const router = useRouter()
const imageStore = useImageStore()

// Data
const isLoading = ref(true)
const error = ref('')
const conversations = ref<Conversation[]>([])
const selectedConversation = ref<Conversation | null>(null)
const newMessage = ref('')
const item = ref<Item | null>(null)
const currentUserId = ref<number | null>(null)
const isTyping = ref(false)
const messageInput = ref<HTMLTextAreaElement | null>(null)
const messageList = ref<HTMLDivElement | null>(null)
const searchQuery = ref('')

const currentItemImage = computed(() => {
  if (!item.value || !item.value.id) return '/placeholder-image.jpg'

  const image = imageStore.getImageByItemId(item.value.id) as any
  return image ? `data:${image.fileType};base64,${image.data}` : '/placeholder-image.jpg'
})

// Consistent avatar colors with better text contrast
const getAvatarColor = (name: string) => {
  // Colors that provide good contrast with white text
  const colors = [
    '#1877F2', '#2E7D32', '#D84315', '#AD1457', '#6A1B9A',
    '#4527A0', '#283593', '#0277BD', '#00695C', '#BF360C'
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
  return price.toString().replace(/\B(?=(\d{3})+(?!\d))/g, " ")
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

// Computed for filtered conversations
const filteredConversations = computed(() => {
  if (!searchQuery.value.trim()) {
    return conversations.value
  }

  const query = searchQuery.value.toLowerCase().trim()
  return conversations.value.filter(
    (conversation) =>
      conversation.userName.toLowerCase().includes(query) ||
      conversation.lastMessage?.content.toLowerCase().includes(query),
  )
})

// Get current user ID from auth store
onMounted(() => {
  if (authStore.user) {
    currentUserId.value = authStore.user.id
  }
})

// Function to select a conversation
const selectConversation = (conversation: Conversation) => {
  console.log("Selecting conversation:", conversation);
  selectedConversation.value = conversation;
  markConversationAsRead(conversation);
  setTimeout(scrollToBottom, 100);

  // Try to fetch the associated item if we have an itemId
  if (conversation.itemId) {
    console.log("Found itemId in conversation, fetching item details:", conversation.itemId);
    fetchItemDetails(conversation.itemId);
  } else {
    console.log("No itemId found in conversation:", conversation);
    item.value = null;
  }
}
// Fetch item details
const fetchItemDetails = async (itemId: number) => {
  console.log("Fetching item details for ID:", itemId);
  try {
    const fetchedItem = await itemService.getItemById(itemId);
    console.log("Successfully fetched item:", fetchedItem);

    item.value = fetchedItem;

    // Log the item.value to ensure it's set correctly
    console.log("item.value after setting:", item.value);

    if (item.value && !item.value.location) {
      item.value.location = {
        id: 0,
        latitude: '',
        longitude: '',
        address: '',
        city: 'Oslo',
        areaCode: '',
        country: ''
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
        slug: ''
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
    isLoading.value = true

    try {
      // Check if conversation already exists
      const existingConversation = conversations.value.find((c) => c.userId === sellerId)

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
          itemId: itemId // Save the itemId for reference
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
            newMessage.value = `Hei! Jeg er interessert i "${item.value.name}". Er den fortsatt tilgjengelig?`
          } else {
            newMessage.value = "Hei! Jeg er interessert i varen din. Er den fortsatt tilgjengelig?"
          }
        } catch (error: any) {
          console.error('Error fetching item:', error)
          newMessage.value = "Hei! Jeg er interessert i varen din. Er den fortsatt tilgjengelig?"
        }
      }

      isLoading.value = false
      setTimeout(scrollToBottom, 100)
    } catch (error: any) {
      console.error('Error fetching seller/item:', error)
      error.value = 'Failed to contact seller. Please try again later.'
      isLoading.value = false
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

// Update the groupedMessages computed property
const groupedMessages = computed(() => {
  if (!selectedConversation.value?.messages) return {}

  // Sort messages chronologically first
  const sortedMessages = [...selectedConversation.value.messages].sort(
    (a: Message, b: Message) => new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime(),
  )

  const groups: Record<string, Message[]> = {}
  sortedMessages.forEach((message) => {
    // If timestamp is ISO-like, e.g. "2025-04-04T09:57:00Z",
    // then slice(0, 10) yields "2025-04-04"
    const dateKey = message.timestamp.slice(0, 10)

    if (!groups[dateKey]) {
      groups[dateKey] = []
    }
    groups[dateKey].push(message)
  })

  // Sort date keys so oldest day is first
  const sortedKeys = Object.keys(groups).sort(
    (a, b) => new Date(a).getTime() - new Date(b).getTime(),
  )

  // Build the final grouped object in sorted order
  const result: Record<string, Message[]> = {}
  sortedKeys.forEach((key) => {
    result[key] = groups[key]
  })
  return result
})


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

// UI adjustments
const adjustTextareaHeight = () => {
  if (!messageInput.value) return

  messageInput.value.style.height = 'auto'
  messageInput.value.style.height = `${messageInput.value.scrollHeight}px`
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

// Update the fetchConversations function
const fetchConversations = async () => {
  console.log('Fetching conversations...')

  if (!authStore.isAuthenticated || !currentUserId.value) {
    console.log('Not authenticated, skipping fetch')
    error.value = 'Please log in to view messages'
    return
  }

  isLoading.value = true
  error.value = ''

  try {
    // Get raw conversations from API
    const rawConversations = await messageService.getConversations()
    console.log('Raw conversations fetched:', rawConversations)

    // Inside fetchConversations
// Group messages by both userId and itemId
    const groupedConversations: { [key: string]: Conversation } = {};

// Process the raw messages
    rawConversations.forEach(rawConversation => {
      // Process each message
      rawConversation.messages.forEach(message => {
        if (!message.itemId) return; // Skip messages without itemId

        const conversationKey = `${rawConversation.userId}-${message.itemId}`;

        if (!groupedConversations[conversationKey]) {
          // Create a new conversation for this user-item combination
          groupedConversations[conversationKey] = {
            userId: rawConversation.userId,
            userName: rawConversation.userName,
            messages: [],
            unreadCount: 0,
            itemId: message.itemId,
            conversationKey: conversationKey
          };
        }

        // Add the message to its specific conversation
        const processedMessage = {
          ...message,
          isSentByMe: message.senderId === currentUserId.value
        };

        groupedConversations[conversationKey].messages.push(processedMessage);

        // Update unread count
        if (!processedMessage.isSentByMe && !message.read) {
          groupedConversations[conversationKey].unreadCount++;
        }
      });
    });

// Convert the grouped conversations to array and set last message
    conversations.value = Object.values(groupedConversations).map(conv => {
      // Sort messages by timestamp
      conv.messages.sort((a, b) =>
        new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime()
      );

      // Set the last message
      if (conv.messages.length > 0) {
        conv.lastMessage = conv.messages[conv.messages.length - 1];
      }

      return conv;
    });

    // Sort conversations by most recent message first
    conversations.value.sort((a, b) => {
      const timeA = a.lastMessage ? new Date(a.lastMessage.timestamp).getTime() : 0
      const timeB = b.lastMessage ? new Date(b.lastMessage.timestamp).getTime() : 0
      return timeB - timeA
    })

    initializeSelectedConversation()
    isLoading.value = false
  } catch (error: any) {
    console.error('Error fetching conversations:', error)
    error.value = error.message || 'Failed to load messages'
    isLoading.value = false
  }
}
const initializeSelectedConversation = () => {
  // If there's already a selected conversation, keep it
  if (selectedConversation.value) return

  // If there are conversations, select the first one
  if (conversations.value.length > 0) {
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
    error.value = 'Unable to determine recipient. Please try again.'
    return
  }

  // Apply the ID fix for user 1
  const adjustedReceiverId = receiverId === 1 ? 2 : receiverId
  console.log(`Determined receiverId: ${adjustedReceiverId}, itemId: ${itemId}`)

  if (!itemId) {
    console.error('No item ID available for this conversation')
    error.value = 'Unable to send message: missing item information.'
    return
  }

  // Get message content and clear input
  const messageContent = newMessage.value.trim()
  newMessage.value = ''

  try {
    // Create temporary message for UI
    const tempMessage = {
      id: Date.now(),
      senderId: currentUserId.value || 0,
      receiverId: adjustedReceiverId,
      senderName: 'Me',
      receiverName: selectedConversation.value?.userName || 'Seller',
      content: messageContent,
      timestamp: new Date().toISOString(),
      read: false,
      isSentByMe: true,
      itemId: itemId
    }

    // Create a unique conversation ID that combines user and item
    const conversationKey = `${adjustedReceiverId}-${itemId}`

    // Find or create conversation based on both user and item
    let existingConversation = conversations.value.find(
      c => c.userId === adjustedReceiverId && c.itemId === itemId
    )

    if (!existingConversation) {
      // Create new conversation if none exists for this user+item combination
      const newConversation = {
        userId: adjustedReceiverId,
        userName: selectedConversation.value?.userName || 'Seller',
        messages: [tempMessage],
        unreadCount: 0,
        lastMessage: tempMessage,
        itemId: itemId,
        conversationKey: conversationKey // Add this for easy lookup
      }

      conversations.value.push(newConversation)
      selectedConversation.value = newConversation
    } else {
      // Use existing conversation for this user+item
      selectedConversation.value = existingConversation

      // Ensure messages array exists
      if (!selectedConversation.value.messages) {
        selectedConversation.value.messages = []
      }

      // Add to existing conversation
      selectedConversation.value.messages.push(tempMessage)
      selectedConversation.value.lastMessage = tempMessage

      // Move this conversation to the top of the list
      const conversationIndex = conversations.value.findIndex(
        c => c.userId === adjustedReceiverId && c.itemId === itemId
      )
      if (conversationIndex > 0) {
        const conversation = conversations.value.splice(conversationIndex, 1)[0]
        conversations.value.unshift(conversation)
      }
    }

    // Scroll to bottom
    setTimeout(scrollToBottom, 50)

    // Send actual message via API
    console.log(`Sending message to ${adjustedReceiverId}: "${messageContent}", itemId: ${itemId}`)
    const sentMessage = await messageService.sendMessage(adjustedReceiverId, messageContent, itemId)
    console.log('Message sent successfully:', sentMessage)

    // Send notification to the recipient
    try {
      const senderName = authStore.user
        ? `${authStore.user.firstname} ${authStore.user.lastname}`
        : 'Someone'
      await notificationService.sendMessageNotification(adjustedReceiverId, senderName)
      console.log('Message notification sent to user:', adjustedReceiverId)
    } catch (notificationError) {
      console.error('Failed to send notification:', notificationError)
    }
  } catch (error: any) {
    console.error('Error sending message:', error)
    error.value = 'Failed to send message. Please try again.'
  }
}

const markConversationAsRead = async (conversation: Conversation) => {
  // Filter messages that are not sent by the current user and are not marked as read
  const unreadMessages = conversation.messages.filter((msg) => !msg.isSentByMe && !msg.read)

  // For each unread message, call the backend API to mark it as read
  for (const msg of unreadMessages) {
    try {
      await messageService.markAsRead(msg.id)
      // Once the API call succeeds, update the message locally
      msg.read = true
    } catch (error: any) {
      console.error('Failed to mark message as read:', msg.id, error)
    }
  }

  // Reset the unread count locally
  conversation.unreadCount = 0
}

onMounted(async () => {
  try {
    if (authStore.isAuthenticated) {
      // First get the current user ID
      if (authStore.user) {
        currentUserId.value = authStore.user.id
        console.log('Current user ID:', currentUserId.value)
      }

      try {
        await fetchConversations()
      } catch (error: any) {
        console.error('Error fetching conversations:', error)
      }

      // Check if we're coming from an item view to contact a seller
      if (route.query.userId && route.query.itemId) {
        try {
          await initializeSellerConversation()
        } catch (error: any) {
          console.error('Error initializing seller conversation:', error)
        }
      } else {
        // Only initialize a selected conversation if we're not contacting a seller
        initializeSelectedConversation()
      }
    } else {
      error.value = 'You must be logged in to view messages'
      await router.push('/login')
    }
  } catch (error: any) {
    console.error('Error in onMounted:', error)
  }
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
  border-color: #0366d6;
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
  border-left: 3px solid #0366d6;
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
  background-color: #0366d6;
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
  border-top-color: #0366d6;
  animation: spin 1s ease-in-out infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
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
  border-color: #0366d6;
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
  color: #0366d6;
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
  color: #0366d6;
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
  color: #0366d6;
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
  background-color: #0366d6;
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
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-5px); }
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
  background-color: #0366d6;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.2s;
}

.retry-button:hover {
  background-color: #0255b8;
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
  color: #0366d6;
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
  background-color: #0366d6;
  color: white;
  cursor: pointer;
}

.send-active:hover {
  background-color: #0255b8;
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

  .sidebar-header, .search-container {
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

  .conversation-snippet, .conversation-time {
    display: none;
  }

  .message-container {
    flex: 1;
  }
}

</style>
