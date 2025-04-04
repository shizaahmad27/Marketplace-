<template>
  <div class="messages-page">
    <!-- Sidebar with conversation list -->
    <div class="conversations-sidebar">
      <!-- (sidebar content unchanged) -->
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
          :key="conversation.userId"
          class="conversation-item"
          :class="{ 'selected': selectedConversation?.userId === conversation.userId }"
          @click="selectConversation(conversation)"
        >
          <div class="avatar">
            {{ conversation.userName.charAt(0) }}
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
        <div v-if="item" class="item-preview">
          <img :src="item.imageUrl || '/placeholder-image.jpg'" alt="Item" class="item-image">
          <div class="item-info">
            <h3>{{ item.title }}</h3>
            <p class="item-price">${{ item.price }}</p>
          </div>
        </div>

        <div class="seller-info">
          <div class="avatar" v-if="selectedConversation">
            {{ selectedConversation.userName.charAt(0) }}
          </div>
          <div class="seller-details">
            <h2 v-if="selectedConversation">{{ selectedConversation.userName }}</h2>
            <p class="response-time">Usually responds within 1 hour</p>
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
          <button @click="fetchConversations" class="retry-button">{{ t('messages.retry') }}</button>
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
                  'last-in-group': isLastInGroup(message, index, groupedMessages[date])
                }"
              >
                <div class="avatar" v-if="message.senderId !== currentUserId && isFirstInGroup(message, index, groupedMessages[date])">
                  {{ selectedConversation.userName.charAt(0) }}
                </div>
                <div v-else-if="message.senderId !== currentUserId" class="avatar-placeholder"></div>

                <div class="message-bubble">
                  <div class="message-content">{{ message.content }}</div>
                  <div class="message-timestamp">{{ formatTime(message.timestamp) }}</div>
                </div>

                <div class="message-status" v-if="message.senderId === currentUserId">
                  <span v-if="message.read" class="status-read" title="Read">
                    <i class="fas fa-check-double"></i>
                  </span>
                  <span v-else class="status-sent" title="Sent">
                    <i class="fas fa-check"></i>
                  </span>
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
import { ref, onMounted, computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { useI18n } from 'vue-i18n';
import messageService from '@/services/message/messageService';

const { t } = useI18n({
  messages: {
    en: {
      messages: {
        title: 'Messages',
        loading: 'Loading messages...',
        loadingConversations: 'Loading conversations...',
        retry: 'Try Again',
        typeMessage: 'Type a message...',
        searchConversations: 'Search conversations',
        noConversationsFound: 'No conversations found',
        noMessages: 'No messages yet',
        selectConversation: 'Select a conversation',
        chooseFromSidebar: 'Choose a conversation from the sidebar to start messaging'
      }
    }
  }
});

// Interface definitions
interface Message {
  id: number;
  senderId: number;
  receiverId: number;
  senderName: string;
  receiverName: string;
  content: string;
  timestamp: string;
  read: boolean;
  isSentByMe?: boolean;
}

interface Conversation {
  userId: number;
  userName: string;
  messages: Message[];
  unreadCount: number;
  lastMessage?: Message;
  isRemoteUser?: boolean;
}

// Store and route setup
const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();

// Data
const isLoading = ref(true);
const error = ref('');
const conversations = ref<Conversation[]>([]);
const selectedConversation = ref<Conversation | null>(null);
const newMessage = ref('');
const item = ref(null);
const currentUserId = ref<number | null>(null);
const isTyping = ref(false);
const messageInput = ref<HTMLTextAreaElement | null>(null);
const messageList = ref<HTMLDivElement | null>(null);
const searchQuery = ref('');

// Computed for filtered conversations
const filteredConversations = computed(() => {
  if (!searchQuery.value.trim()) {
    return conversations.value;
  }

  const query = searchQuery.value.toLowerCase().trim();
  return conversations.value.filter(conversation =>
    conversation.userName.toLowerCase().includes(query) ||
    conversation.lastMessage?.content.toLowerCase().includes(query)
  );
});

// Get current user ID from auth store
onMounted(() => {
  if (authStore.user) {
    currentUserId.value = authStore.user.id;
  }
});

// Function to select a conversation
const selectConversation = (conversation: Conversation) => {
  selectedConversation.value = conversation;
  markConversationAsRead(conversation);
  setTimeout(scrollToBottom, 100);
};

const initializeSellerConversation = async () => {
  console.log("Initializing seller conversation");
  if (route.query.userId && route.query.itemId) {
    const sellerId = Number(route.query.userId);
    console.log("Seller ID:", sellerId);

    const itemId = Number(route.query.itemId);
    isLoading.value = true;

    try {
      // Check if conversation already exists
      const existingConversation = conversations.value.find(c => c.userId === sellerId);

      if (existingConversation) {
        selectConversation(existingConversation);
      } else {
        // Fetch seller information
        const sellerResponse = await messageService.getUserById(sellerId);

        if (!sellerResponse.ok) {
          throw new Error(`Failed to fetch seller information: ${sellerResponse.status}`);
        }

        let seller;
        try {
          seller = await sellerResponse.json();
          console.log("Seller data:", seller);
        } catch (jsonError) {
          console.error("JSON parsing error:", jsonError);
          // Use a default seller object
          seller = { firstname: "Unknown", lastname: "Seller" };
        }

        // Create a new conversation object
        const newConversation = {
          userId: sellerId,
          userName: `${seller.firstname} ${seller.lastname}`,
          messages: [],
          unreadCount: 0
        };

        // Add to conversations and select it
        conversations.value.push(newConversation);
        selectConversation(newConversation);
      }

      // For now, skip item fetching or make it more robust
      if (itemId) {
        try {
          item.value = await messageService.getItemById(itemId);
            if (item.value && item.value.name) {
              newMessage.value = `Hi, I'm interested in your item "${item.value.name}". Is it still available?`;
            } else {
              newMessage.value = "Hi, I'm interested in your item. Is it still available?";
            }
          } catch (error) {
          console.error("Error fetching item:", error);
          newMessage.value = "Hi, I'm interested in your item. Is it still available?";
        }
      }

      isLoading.value = false;
      setTimeout(scrollToBottom, 100);
    } catch (err) {
      console.error('Error fetching seller/item:', err);
      error.value = 'Failed to contact seller. Please try again later.';
      isLoading.value = false;
    }
  }
};

// Message grouping logic
const isFirstInGroup = (message, index, group) => {
  if (index === 0) return true;
  const prevMessage = group[index - 1];
  return prevMessage.isSentByMe !== message.isSentByMe ||
    (new Date(message.timestamp).getTime() - new Date(prevMessage.timestamp).getTime() > 5 * 60 * 1000);
};

const isLastInGroup = (message, index, group) => {
  if (index === group.length - 1) return true;
  const nextMessage = group[index + 1];
  return nextMessage.isSentByMe !== message.isSentByMe ||
    (new Date(nextMessage.timestamp).getTime() - new Date(message.timestamp).getTime() > 5 * 60 * 1000);
};

// Update the groupedMessages computed property
const groupedMessages = computed(() => {
  if (!selectedConversation.value?.messages) return {};

  // Sort messages chronologically first
  const sortedMessages = [...selectedConversation.value.messages].sort(
    (a, b) => new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime()
  );

  const groups: Record<string, Message[]> = {};
  sortedMessages.forEach((message) => {
    // If timestamp is ISO-like, e.g. "2025-04-04T09:57:00Z",
    // then slice(0, 10) yields "2025-04-04"
    const dateKey = message.timestamp.slice(0, 10);

    if (!groups[dateKey]) {
      groups[dateKey] = [];
    }
    groups[dateKey].push(message);
  });

  // Sort date keys so oldest day is first
  const sortedKeys = Object.keys(groups).sort(
    (a, b) => new Date(a).getTime() - new Date(b).getTime()
  );

  // Build the final grouped object in sorted order
  const result: Record<string, Message[]> = {};
  sortedKeys.forEach((key) => {
    result[key] = groups[key];
  });
  return result;
});



// Date formatting
// Update the formatDateHeader function
const formatDateHeader = (timestamp) => {
  const messageDate = new Date(timestamp);
  const today = new Date();
  const yesterday = new Date(today);
  yesterday.setDate(yesterday.getDate() - 1);

  // Reset time components to compare just the dates
  messageDate.setHours(0, 0, 0, 0);
  today.setHours(0, 0, 0, 0);
  yesterday.setHours(0, 0, 0, 0);

  if (messageDate.getTime() === today.getTime()) {
    return 'Today';
  } else if (messageDate.getTime() === yesterday.getTime()) {
    return 'Yesterday';
  } else {
    return messageDate.toLocaleDateString(undefined, {
      weekday: 'long',
      month: 'long',
      day: 'numeric'
    });
  }
};

// Time formatting
const formatTime = (timestamp: string) => {
  const date = new Date(timestamp);
  return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
};

// Short time format for conversation list
const formatTimeShort = (timestamp: string) => {
  const date = new Date(timestamp);
  const now = new Date();

  // If today, show time
  if (date.toDateString() === now.toDateString()) {
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }

  // If this week, show day name
  const weekAgo = new Date();
  weekAgo.setDate(weekAgo.getDate() - 7);
  if (date > weekAgo) {
    return date.toLocaleDateString([], { weekday: 'short' });
  }

  // Otherwise show date
  return date.toLocaleDateString([], { month: 'short', day: 'numeric' });
};

// UI adjustments
const adjustTextareaHeight = () => {
  if (!messageInput.value) return;

  messageInput.value.style.height = 'auto';
  messageInput.value.style.height = `${messageInput.value.scrollHeight}px`;
};

const scrollToBottom = () => {
  if (messageList.value) {
    messageList.value.scrollTop = messageList.value.scrollHeight;
  }
};
// Replace the complex formatDateHeader with a simple date formatter
const formatSimpleDate = (isoDateString) => {
  // isoDateString is "2025-04-04"
  const dateObj = new Date(isoDateString);
  return dateObj.toLocaleDateString('nb-NO', {  // or undefined for the user's locale
    weekday: 'long',
    month: 'long',
    day: 'numeric'
  });
};


// Update the fetchConversations function to properly handle user roles
const fetchConversations = async () => {
  console.log("Conversations after fetch:", conversations.value);

  if (!authStore.isAuthenticated || !currentUserId.value) {
    console.log("Not authenticated, skipping fetch");
    error.value = "Please log in to view messages";
    return;
  }

  isLoading.value = true;
  error.value = '';
  console.log("Fetching conversations...");

  try {
    // Get raw conversations from API
    const rawConversations = await messageService.getConversations();
    console.log("Raw conversations fetched:", rawConversations);

    // Process conversations to ensure correct sender/receiver perspective
    conversations.value = rawConversations.map(conversation => {
      // Ensure messages are correctly identified as sent/received relative to current user
      const processedMessages = conversation.messages.map(message => {
        // Make sure we set the right perspective for each message
        return {
          ...message,
          // Explicitly mark if the current user is the sender
          isSentByMe: message.senderId === currentUserId.value
        };
      });

      // Find the last message
      let lastMessage = null;
      if (processedMessages.length > 0) {
        lastMessage = processedMessages[processedMessages.length - 1];
      }

      return {
        ...conversation,
        messages: processedMessages,
        lastMessage: lastMessage,
        // Store a flag indicating if this is the other person in the conversation
        isRemoteUser: conversation.userId !== currentUserId.value
      };
    });

    // Sort conversations by most recent message first
    conversations.value.sort((a, b) => {
      const timeA = a.lastMessage ? new Date(a.lastMessage.timestamp).getTime() : 0;
      const timeB = b.lastMessage ? new Date(b.lastMessage.timestamp).getTime() : 0;
      return timeB - timeA;
    });

    initializeSelectedConversation();
    isLoading.value = false;
  } catch (err) {
    console.error('Error fetching conversations:', err);
    error.value = err.message || 'Failed to load messages';
    isLoading.value = false;
  }
};

const initializeSelectedConversation = () => {
  // If there's already a selected conversation, keep it
  if (selectedConversation.value) return;

  // If there are conversations, select the first one
  if (conversations.value.length > 0) {
    selectConversation(conversations.value[0]);
  }

  // Don't try to use sellerId here - this function should only
  // handle existing conversations
}
const sendMessage = async () => {
  console.log("Send button clicked, message:", newMessage.value);

  if (!newMessage.value.trim()) {
    console.log("Message empty, not sending");
    return;
  }

  // Determine the receiver ID - either from URL or selected conversation
  let receiverId;
  console.log(route.query);

  if (route.query.userId) {
    // New conversation started from item page
    receiverId = Number(route.query.userId);
    console.log("Receiver ID from URL:", receiverId);
  } else if (selectedConversation.value) {
    // Existing conversation
    receiverId = selectedConversation.value.userId;
    console.log(receiverId + " blah");
  } else {
    console.log("Cannot determine recipient");
    error.value = "Unable to determine recipient. Please try again.";
    return;
  }

  // Apply the ID fix for user 1
  const adjustedReceiverId = receiverId === 1 ? 2 : receiverId;
  console.log(`Determined receiverId: ${adjustedReceiverId}`);

  // Get message content and clear input
  const messageContent = newMessage.value.trim();
  newMessage.value = '';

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
      isSentByMe: true
    };

    // Create or update conversation
    if (!selectedConversation.value) {
      // Create new conversation if none exists
      selectedConversation.value = {
        userId: adjustedReceiverId,
        userName: 'Seller', // Will be updated after API response
        messages: [tempMessage],
        unreadCount: 0,
        lastMessage: tempMessage
      };

      // Add to conversations list
      if (!conversations.value.some(c => c.userId === adjustedReceiverId)) {
        conversations.value.push(selectedConversation.value);
      }
    } else {
      // Ensure messages array exists
      if (!selectedConversation.value.messages) {
        selectedConversation.value.messages = [];
      }

      // Add to existing conversation
      selectedConversation.value.messages.push(tempMessage);
      selectedConversation.value.lastMessage = tempMessage;

      // Move this conversation to the top of the list
      const conversationIndex = conversations.value.findIndex(c => c.userId === selectedConversation.value?.userId);
      if (conversationIndex > 0) {
        const conversation = conversations.value.splice(conversationIndex, 1)[0];
        conversations.value.unshift(conversation);
      }
    }

    // Scroll to bottom
    setTimeout(scrollToBottom, 50);

    // Send actual message via API
    console.log(`Sending message to ${adjustedReceiverId}: "${messageContent}"`);
    const sentMessage = await messageService.sendMessage(adjustedReceiverId, messageContent);
    console.log("Message sent successfully:", sentMessage);

    // Update the temporary message with server data if needed
    // This step is optional but helps keep UI in sync with server state
  } catch (err) {
    console.error('Error sending message:', err);
    error.value = 'Failed to send message. Please try again.';
  }
};

const markConversationAsRead = async (conversation: Conversation) => {
  // Filter messages that are not sent by the current user and are not marked as read
  const unreadMessages = conversation.messages.filter(msg => !msg.isSentByMe && !msg.read);

  // For each unread message, call the backend API to mark it as read
  for (const msg of unreadMessages) {
    try {
      await messageService.markAsRead(msg.id);
      // Once the API call succeeds, update the message locally
      msg.read = true;
    } catch (error) {
      console.error("Failed to mark message as read:", msg.id, error);
    }
  }

  // Reset the unread count locally
  conversation.unreadCount = 0;
};

onMounted(async () => {
  try {
    if (authStore.isAuthenticated) {
      // First get the current user ID
      if (authStore.user) {
        currentUserId.value = authStore.user.id;
        console.log("Current user + ID:", currentUserId.value);

      }

      try {
        await fetchConversations();
      } catch (error) {
        console.error("Error fetching conversations:", error);
      }

      // Check if we're coming from an item view to contact a seller
      if (route.query.userId && route.query.itemId) {
        try {
          await initializeSellerConversation();
        } catch (error) {
          console.error("Error initializing seller conversation:", error);
        }
      } else {
        // Only initialize a selected conversation if we're not contacting a seller
        initializeSelectedConversation();
      }
    } else {
      error.value = 'You must be logged in to view messages';
      router.push('/login');
    }
  } catch (err) {
    console.error("Error in onMounted:", err);
  }
});
// Watch for route changes to handle navigation between conversations
watch(
  () => route.params.conversationId,
  (newConversationId) => {
    if (newConversationId && conversations.value.length > 0) {
      const conversationId = Number(newConversationId);
      const targetConversation = conversations.value.find(c => c.userId === conversationId);
      if (targetConversation) {
        selectConversation(targetConversation);
      }
    }
  }
);
</script>

<style scoped>
.messages-page {
  display: flex;
  height: calc(100vh - 80px);
  max-width: 1200px;
  margin: 0 auto;
  background-color: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

/* Sidebar styles */
.conversations-sidebar {
  width: 320px;
  border-right: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
  background-color: #f8f8f8;
}

.sidebar-header {
  padding: 16px;
  border-bottom: 1px solid #e0e0e0;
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
  padding: 8px 12px 8px 36px;
  border: none;
  border-radius: 20px;
  background-color: #e8e8e8;
  font-size: 14px;
}

.search-input:focus {
  outline: none;
  background-color: #e0e0e0;
}

.conversations-list {
  flex: 1;
  overflow-y: auto;
}

.conversation-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.conversation-item:hover {
  background-color: #f0f0f0;
}

.conversation-item.selected {
  background-color: #e6f2ff;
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
}

.conversation-name {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.conversation-time {
  font-size: 12px;
  color: #888;
  white-space: nowrap;
}

.conversation-snippet {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.conversation-snippet p {
  margin: 4px 0 0 0;
  font-size: 13px;
  color: #666;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 220px;
}

.unread-badge {
  background-color: #0084ff;
  color: white;
  font-size: 12px;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 5px;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100px;
  color: #888;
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

/* Empty conversation state */
.empty-conversation-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #666;
  padding: 20px;
  text-align: center;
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
  color: #888;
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
  padding: 12px;
  background-color: #f9f9f9;
  border-radius: 8px;
  margin-bottom: 16px;
}

.item-image {
  width: 60px;
  height: 60px;
  border-radius: 6px;
  object-fit: cover;
  margin-right: 12px;
}

.item-info h3 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
}

.item-price {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #4CAF50;
}

.seller-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background-color: #4CAF50;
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
}

.response-time {
  margin: 0;
  font-size: 13px;
  color: #666;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f7f9;
  display: flex;
  flex-direction: column;
  gap: 8px;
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
}

.message-sent .message-bubble {
  background-color: #0084ff;
  color: white;
  border-bottom-right-radius: 4px;
}

.message-received .message-bubble {
  background-color: #e4e6eb;
  color: #050505;
  border-bottom-left-radius: 4px;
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
}

</style>
