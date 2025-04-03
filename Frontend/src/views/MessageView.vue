<template>
  <div class="message-container">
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

      <template v-else>
        <!-- Date separator -->
        <div class="date-separator">
          <span>{{ formatDateHeader(new Date()) }}</span>
        </div>

        <!-- Messages -->
        <div
          v-for="(message, index) in selectedConversation?.messages || []"
          :key="message.id"
          class="message"
          :class="{
            'message-sent': message.senderId === currentUserId,
            'message-received': message.senderId !== currentUserId,
            'first-in-group': isFirstInGroup(message, index),
            'last-in-group': isLastInGroup(message, index)
          }"
        >
          <div class="avatar" v-if="message.senderId !== currentUserId && isFirstInGroup(message, index)">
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
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { useI18n } from 'vue-i18n';
import messageService from '@/services/message/messageService';

const { t } = useI18n({
  messages: {
    en: {
      messages: {
        loading: 'Loading messages...',
        retry: 'Try Again',
        typeMessage: 'Type a message...'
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
}

interface Conversation {
  userId: number;
  userName: string;
  messages: Message[];
  unreadCount: number;
  lastMessage?: Message;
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

// Get current user ID from auth store
onMounted(() => {
  if (authStore.user) {
    currentUserId.value = authStore.user.id;
  }
});

const initializeSelectedConversation = () => {
  if (conversations.value && conversations.value.length > 0 && !selectedConversation.value) {
    console.log("Initializing selected conversation from first available conversation");
    selectedConversation.value = conversations.value[0];
  }
};

// Message grouping logic
const isFirstInGroup = (message: Message, index: number) => {
  if (index === 0) return true;
  const prevMessage = selectedConversation.value!.messages[index - 1];
  return prevMessage.senderId !== message.senderId ||
         (new Date(message.timestamp).getTime() - new Date(prevMessage.timestamp).getTime() > 5 * 60 * 1000);
};

const isLastInGroup = (message: Message, index: number) => {
  if (index === selectedConversation.value!.messages.length - 1) return true;
  const nextMessage = selectedConversation.value!.messages[index + 1];
  return nextMessage.senderId !== message.senderId ||
         (new Date(nextMessage.timestamp).getTime() - new Date(message.timestamp).getTime() > 5 * 60 * 1000);
};

// Date formatting
const formatDateHeader = (date: Date) => {
  const today = new Date();
  const yesterday = new Date(today);
  yesterday.setDate(yesterday.getDate() - 1);

  if (date.toDateString() === today.toDateString()) {
    return 'Today';
  } else if (date.toDateString() === yesterday.toDateString()) {
    return 'Yesterday';
  } else {
    return date.toLocaleDateString(undefined, {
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

// Initialize seller conversation from item information
const initializeSellerConversation = async () => {
  console.log("Initializing seller conversation");
  if (route.query.userId && route.query.itemId) {
    let sellerId = Number(route.query.userId);
    console.log("Seller ID:", sellerId);

    // Temporary fix: If the seller ID is 1, redirect to user with ID 2
    if (sellerId === 1) {
      console.log('Redirecting from non-existent user ID 1 to user ID 2');
      sellerId = 2;
    }

    const itemId = Number(route.query.itemId);
    isLoading.value = true;

    try {
      // Fetch item information
      const itemResponse = await fetch(`/api/items/${itemId}`);
      if (itemResponse.ok) {
        item.value = await itemResponse.json();
      }

      // Fetch seller information
      const sellerResponse = await fetch(`/api/users/${sellerId}`);
      if (!sellerResponse.ok) {
        throw new Error('Failed to fetch seller information');
      }

      const seller = await sellerResponse.json();

      // Check if conversation already exists
      const existingConversation = conversations.value.find(c => c.userId === sellerId);

      if (existingConversation) {
        selectedConversation.value = existingConversation;
      } else {
        // Create a new conversation object
        const newConversation = {
          userId: sellerId,
          userName: `${seller.firstname} ${seller.lastname}`,
          messages: [],
          unreadCount: 0
        };

        // Add to conversations and select it
        conversations.value.push(newConversation);
        selectedConversation.value = newConversation;

        // Set a default message about the item
        newMessage.value = `Hi, I'm interested in your item "${item.value?.title}". Is it still available?`;
      }

      isLoading.value = false;

      // Scroll to bottom after content loads
      setTimeout(scrollToBottom, 100);
    } catch (err) {
      console.error('Error fetching seller/item:', err);
      error.value = 'Failed to contact seller. Please try again later.';
      isLoading.value = false;
    }
  }
};

// Fetch all conversations using the message service
const fetchConversations = async () => {
  if (!authStore.isAuthenticated) {
    console.log("Not authenticated, skipping fetch");
    error.value = "Please log in to view messages";
    return;
  }

  isLoading.value = true;
  error.value = '';
  console.log("Fetching conversations...");

  try {
    conversations.value = await messageService.getConversations();
    console.log("Conversations fetched:", conversations.value);

    initializeSelectedConversation();
    console.log("Conversations fetched:", conversations.value);
    isLoading.value = false;
  } catch (err: any) {
    console.error('Error fetching conversations:', err);
    error.value = err.message || 'Failed to load messages';
    isLoading.value = false;
  }
};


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
      read: false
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

// Update onMounted to initialize the conversation with the seller
onMounted(async () => {
  if (authStore.isAuthenticated) {
    await fetchConversations();

    // Check if we're coming from an item page to contact a seller
    if (route.query.userId && route.query.itemId) {
      await initializeSellerConversation();
    }
  } else {
    error.value = 'You must be logged in to view messages';
    router.push('/login');
  }
});
</script>

<style scoped>
.message-container {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 80px);
  max-width: 960px;
  margin: 0 auto;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  background-color: #fff;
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
  margin-top: 4px;
  text-align: right;
  opacity: 0.7;
}

.message-sent .message-timestamp {
  color: rgba(255, 255, 255, 0.8);
}

.message-status {
  margin-left: 6px;
  font-size: 12px;
  color: #8c8c8c;
}

.status-read {
  color: #0084ff;
}

.typing-indicator {
  align-self: flex-start;
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.typing-bubble {
  background-color: #e4e6eb;
  padding: 10px 16px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.typing-bubble span {
  display: inline-block;
  width: 8px;
  height: 8px;
  margin: 0 2px;
  background-color: #888;
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out both;
}

.typing-bubble span:nth-child(1) {
  animation-delay: -0.32s;
}

.typing-bubble span:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes typing {
  0%, 80%, 100% { transform: scale(0.4); }
  40% { transform: scale(1.0); }
}

.message-input-container {
  padding: 12px 16px;
  border-top: 1px solid #eaeaea;
  background-color: #fff;
}

.message-input-wrapper {
  display: flex;
  align-items: flex-end;
  background-color: #f0f2f5;
  border-radius: 24px;
  padding: 8px 12px;
}

textarea {
  flex: 1;
  border: none;
  background: transparent;
  padding: 8px;
  max-height: 120px;
  min-height: 24px;
  resize: none;
  font-family: inherit;
  font-size: 15px;
  outline: none;
  line-height: 1.4;
}

.message-actions {
  display: flex;
  align-items: center;
}

.attach-button, .send-button {
  background: none;
  border: none;
  cursor: pointer;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: #888;
  transition: all 0.2s;
}

.attach-button:hover {
  background-color: rgba(0, 0, 0, 0.05);
}

.send-button {
  color: #bbb;
}

.send-active {
  color: #0084ff;
}

.send-active:hover {
  background-color: rgba(0, 132, 255, 0.1);
}

.loading-messages {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  gap: 16px;
  color: #666;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-radius: 50%;
  border-top: 4px solid #0084ff;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
  color: #666;
  gap: 16px;
}

.error-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: #ff6b6b;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
}

.retry-button {
  padding: 8px 16px;
  background-color: #0084ff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}
</style>
