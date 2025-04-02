<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRoute } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { useI18n } from 'vue-i18n'; // Add i18n import

// Get translation function
const { t } = useI18n();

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
const currentUserId = computed(() => authStore.user?.id || 0);

// UI state
const conversations = ref<Conversation[]>([]);
const selectedConversation = ref<Conversation | null>(null);
const newMessage = ref('');
const isLoading = ref(true);
const error = ref('');

const showUserSelection = ref(false);
const users = ref([]);
const loadingUsers = ref(false);
const userError = ref('');


const fetchUsers = async () => {
  loadingUsers.value = true;
  userError.value = '';

  try {
    const response = await fetch('http://localhost:8080/api/auth/users');

    // Log the raw response for debugging
    const rawText = await response.text();
    console.log('Raw response:', rawText);

    // Try to parse the response as JSON only if it's not empty
    let userData = [];
    if (rawText.trim()) {
      try {
        userData = JSON.parse(rawText);
      } catch (parseError) {
        console.error('JSON parse error:', parseError);
        throw new Error('Invalid response format from server');
      }
    }

    // Filter out the current user
    users.value = userData.filter(user => user.id !== currentUserId.value);
    loadingUsers.value = false;
  } catch (err) {
    console.error('Error fetching users:', err);
    userError.value = 'Failed to load users. Please try again.';
    loadingUsers.value = false;
  }
};

// Add this method to start a new conversation
const startConversation = async (user) => {
  if (!authStore.user) {
    userError.value = 'You must be logged in to start a conversation.';
    return;
  }

  try {
    // Make sure user exists
    if (!user) {
      userError.value = 'Please select a recipient first.';
      return;
    }

    // Send the first message to start the conversation
    const response = await fetch(`/api/messages/startConversation?senderEmail=${authStore.user.email}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        recipientId: user.id,
        message: newMessage.value.trim() || "Hello!" // Default message
      })
    });

    if (!response.ok) {
      throw new Error('Failed to start conversation');
    }

    // Rest of your function remains the same
    // ...
  } catch (err) {
    console.error('Error starting conversation:', err);
    userError.value = 'Failed to start conversation. Please try again.';
  }
};

// Update the onMounted hook to include:
onMounted(() => {
  fetchConversations();
  fetchUsers(); // Pre-fetch users
});

const fetchConversations = async () => {
  isLoading.value = true;
  error.value = '';

  try {
    // Get conversations for current user
    const sentResponse = await fetch(`/api/messages/sent?email=${authStore.user.email}`);
    const receivedResponse = await fetch(`/api/messages/received?email=${authStore.user.email}`);

    if (!sentResponse.ok || !receivedResponse.ok) {
      throw new Error('Failed to fetch messages');
    }

    const sentMessages = await sentResponse.json();
    const receivedMessages = await receivedResponse.json();

    // Combine and process messages to create conversations
    const allMessages = [...sentMessages, ...receivedMessages];
    const conversationMap = new Map();

    // Process each message to build conversations
    allMessages.forEach(msg => {
      const isIncoming = msg.sender.id !== currentUserId.value;
      const otherUserId = isIncoming ? msg.sender.id : msg.receiver.id;
      const otherUserName = isIncoming
        ? `${msg.sender.firstname} ${msg.sender.lastname}`
        : `${msg.receiver.firstname} ${msg.receiver.lastname}`;

      // Format the message
      const formattedMsg = {
        id: msg.id,
        senderId: msg.sender.id,
        receiverId: msg.receiver.id,
        senderName: msg.sender.id === currentUserId.value ? 'Me' : `${msg.sender.firstname} ${msg.sender.lastname}`,
        receiverName: msg.receiver.id === currentUserId.value ? 'Me' : `${msg.receiver.firstname} ${msg.receiver.lastname}`,
        content: msg.message,
        timestamp: msg.timestamp,
        read: msg.seen
      };

      // Get or create the conversation
      if (!conversationMap.has(otherUserId)) {
        conversationMap.set(otherUserId, {
          userId: otherUserId,
          userName: otherUserName,
          messages: [],
          unreadCount: 0
        });
      }

      const conversation = conversationMap.get(otherUserId);
      conversation.messages.push(formattedMsg);

      // Count unread messages
      if (isIncoming && !msg.seen) {
        conversation.unreadCount++;
      }
    });

    // Sort messages by timestamp for each conversation
    conversationMap.forEach(conv => {
      conv.messages.sort((a, b) => new Date(a.timestamp) - new Date(b.timestamp));
      if (conv.messages.length > 0) {
        conv.lastMessage = conv.messages[conv.messages.length - 1];
      }
    });

    // Convert to array and sort by last message timestamp (newest first)
    conversations.value = Array.from(conversationMap.values())
      .sort((a, b) => {
        if (!a.lastMessage) return 1;
        if (!b.lastMessage) return -1;
        return new Date(b.lastMessage.timestamp) - new Date(a.lastMessage.timestamp);
      });

    // Check if we should open a specific conversation
    if (route.query.userId) {
      const userId = Number(route.query.userId);
      const conversation = conversations.value.find(c => c.userId === userId);
      if (conversation) {
        selectConversation(conversation);
      }
    }

    isLoading.value = false;
  } catch (err) {
    console.error('Error fetching conversations:', err);
    error.value = 'Failed to load conversations. Please try again later.';
    isLoading.value = false;
  }
};

const selectConversation = (conversation: Conversation) => {
  selectedConversation.value = conversation;

  // Mark messages as read
  conversation.messages.forEach(msg => {
    if (msg.receiverId === currentUserId.value && !msg.read) {
      msg.read = true;
    }
  });
  conversation.unreadCount = 0;

  // Scroll to bottom of message container
  setTimeout(() => {
    const container = document.querySelector('.message-list');
    if (container) {
      container.scrollTop = container.scrollHeight;
    }
  }, 100);
};

const sendMessage = async () => {
  if (!newMessage.value.trim() || !selectedConversation.value) return;

  const conversation = selectedConversation.value;

  const message: Message = {
    id: Date.now(), // temporary ID
    senderId: currentUserId.value,
    receiverId: conversation.userId,
    senderName: 'Me',
    receiverName: conversation.userName,
    content: newMessage.value.trim(),
    timestamp: new Date().toISOString(),
    read: false
  };

  // Add to UI immediately for better UX
  conversation.messages.push(message);
  conversation.lastMessage = message;

  // Clear input
  newMessage.value = '';

  // Scroll to bottom
  setTimeout(() => {
    const container = document.querySelector('.message-list');
    if (container) {
      container.scrollTop = container.scrollHeight;
    }
  }, 100);

  try {
    // Replace with actual API call
    // await fetch('/api/messages', {
    //   method: 'POST',
    //   headers: {
    //     'Content-Type': 'application/json',
    //   },
    //   body: JSON.stringify({
    //     receiverId: conversation.userId,
    //     content: message.content
    //   }),
    // });

    // Simulate API delay
    await new Promise(resolve => setTimeout(resolve, 500));

    // Message sent successfully
    console.log('Message sent successfully');
  } catch (err) {
    console.error('Error sending message:', err);
    error.value = 'Failed to send message. Please try again.';
  }
};

const formatTime = (timestamp: string) => {
  const date = new Date(timestamp);
  const today = new Date();
  const yesterday = new Date(today);
  yesterday.setDate(yesterday.getDate() - 1);

  if (date.toDateString() === today.toDateString()) {
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  } else if (date.toDateString() === yesterday.toDateString()) {
    return 'Yesterday';
  } else {
    return date.toLocaleDateString();
  }
};

// Initialize on component mount
onMounted(() => {
  fetchConversations();
});
</script>

<template>
  <div class="messages-container">
    <div class="sidebar">
      <h2>{{ t('messages.title') }}</h2>
      <div v-if="isLoading" class="loading">
        <div class="spinner"></div>
        <p>{{ t('messages.loading') }}</p>
      </div>
      <div v-else-if="error" class="error">
        {{ error }}
      </div>
      <div v-else class="conversation-list">
        <!-- Add a "New Message" button at the top -->
        <div class="new-message-btn" @click="showUserSelection = true">
          <i class="icon-plus"></i>
          <span>{{ t('messages.newMessage') }}</span>
        </div>

        <div v-if="conversations.length === 0" class="empty-state">
          <p>{{ t('messages.noConversations') }}</p>
          <p>{{ t('messages.startNew') }}</p>
        </div>

        <div
          v-for="conversation in conversations"
          :key="conversation.userId"
          class="conversation-item"
          :class="{ active: selectedConversation?.userId === conversation.userId }"
          @click="selectConversation(conversation)"
        >
          <div class="avatar">{{ conversation.userName.charAt(0) }}</div>
          <div class="conversation-details">
            <div class="conversation-header">
              <h3>{{ conversation.userName }}</h3>
              <span class="timestamp" v-if="conversation.lastMessage">
                {{ formatTime(conversation.lastMessage.timestamp) }}
              </span>
            </div>
            <div class="preview-container">
              <p class="preview-text" v-if="conversation.lastMessage">
                {{ conversation.lastMessage.content }}
              </p>
              <span v-if="conversation.unreadCount > 0" class="unread-badge">
                {{ conversation.unreadCount }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- User selection overlay -->
    <div v-if="showUserSelection" class="user-selection-overlay">
      <div class="user-selection-container">
        <div class="user-selection-header">
          <h2>{{ t('messages.selectUser') }}</h2>
          <button class="close-btn" @click="showUserSelection = false">×</button>
        </div>

        <div v-if="loadingUsers" class="loading">
          <div class="spinner"></div>
          <p>{{ t('messages.loadingUsers') }}</p>
        </div>

        <div v-else-if="userError" class="error">
          {{ userError }}
        </div>

        <div v-else-if="users.length === 0" class="empty-state">
          <p>{{ t('messages.noUsers') }}</p>
        </div>

        <div v-else class="user-list">
          <div
            v-for="user in users"
            :key="user.id"
            class="user-item"
            @click="startConversation(user)"
          >
            <div class="avatar">{{ user.firstname.charAt(0) }}</div>
            <div class="user-details">
              <h3>{{ user.firstname }} {{ user.lastname }}</h3>
              <p>{{ user.email }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="message-area">
      <div v-if="!selectedConversation" class="empty-state-message">
        <div class="empty-state-content">
          <h2>{{ t('messages.selectConversation') }}</h2>
          <p>{{ t('messages.chooseOrStart') }}</p>
          <button @click="showUserSelection = true" class="start-new-btn">
            {{ t('messages.startNewBtn') }}
          </button>
        </div>
      </div>

      <template v-else>
        <div class="message-header">
          <h2>{{ selectedConversation.userName }}</h2>
        </div>

        <div class="message-list">
          <div
            v-for="message in selectedConversation.messages"
            :key="message.id"
            class="message"
            :class="{
              'message-sent': message.senderId === currentUserId,
              'message-received': message.senderId !== currentUserId
            }"
          >
            <div class="message-content">
              {{ message.content }}
            </div>
            <div class="message-timestamp">
              {{ formatTime(message.timestamp) }}
            </div>
          </div>
        </div>

        <div class="message-input">
          <textarea
            v-model="newMessage"
            :placeholder="t('messages.typeMessage')"
            @keydown.enter.prevent="sendMessage"
          ></textarea>
          <button @click="sendMessage" :disabled="!newMessage.trim()">
            {{ t('messages.send') }}
          </button>
        </div>
      </template>
    </div>
  </div>
</template>
<style scoped>
.messages-container {
  display: flex;
  height: calc(100vh - 80px);
  max-width: 1200px;
  margin: 0 auto;
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.sidebar {
  width: 300px;
  border-right: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
  background-color: #f8f8f8;
}

.sidebar h2 {
  padding: 16px;
  margin: 0;
  border-bottom: 1px solid #e0e0e0;
  font-size: 18px;
}

.conversation-list {
  overflow-y: auto;
  flex: 1;
}

.conversation-item {
  display: flex;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.conversation-item:hover {
  background-color: #f0f0f0;
}

.conversation-item.active {
  background-color: #e8f4fd;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #4CAF50;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  margin-right: 12px;
}

.conversation-details {
  flex: 1;
  min-width: 0;
}

.conversation-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.conversation-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.timestamp {
  font-size: 12px;
  color: #666;
  white-space: nowrap;
}

.preview-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.preview-text {
  margin: 0;
  color: #666;
  font-size: 14px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 200px;
}

.unread-badge {
  min-width: 20px;
  height: 20px;
  border-radius: 10px;
  background-color: #4CAF50;
  color: white;
  font-size: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6px;
}

.message-area {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.message-header {
  padding: 16px;
  border-bottom: 1px solid #e0e0e0;
}

.message-header h2 {
  margin: 0;
  font-size: 18px;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  background-color: #f9f9f9;
}

.message {
  max-width: 70%;
  border-radius: 18px;
  padding: 10px 16px;
  position: relative;
}

.message-sent {
  align-self: flex-end;
  background-color: #dcf8c6;
}

.message-received {
  align-self: flex-start;
  background-color: white;
  border: 1px solid #e0e0e0;
}

.message-content {
  font-size: 15px;
  margin-bottom: 4px;
  word-wrap: break-word;
}

.message-timestamp {
  font-size: 11px;
  color: #666;
  text-align: right;
}

.message-input {
  display: flex;
  padding: 12px;
  border-top: 1px solid #e0e0e0;
  background-color: white;
}

.message-input textarea {
  flex: 1;
  padding: 12px;
  border: 1px solid #e0e0e0;
  border-radius: 24px;
  resize: none;
  font-family: inherit;
  font-size: 15px;
  height: 24px;
  max-height: 100px;
  overflow-y: auto;
}

.new-message-btn {
  padding: 12px 16px;
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  border-bottom: 1px solid #f0f0f0;
  color: #4CAF50;
  font-weight: 500;
}

.new-message-btn:hover {
  background-color: #f0f0f0;
}

.user-selection-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.user-selection-container {
  width: 400px;
  max-height: 80vh;
  background-color: white;
  border-radius: 8px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.user-selection-header {
  padding: 16px;
  border-bottom: 1px solid #e0e0e0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-selection-header h2 {
  margin: 0;
  font-size: 18px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #666;
}

.user-list {
  overflow-y: auto;
  max-height: 60vh;
}

.user-item {
  display: flex;
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
}

.user-item:hover {
  background-color: #f0f0f0;
}

.user-details {
  margin-left: 12px;
}

.user-details {
  margin-left: 12px;
}
.user-details h3 {
  margin: 0 0 4px 0;
  font-size: 16px;
}

.user-details p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.start-new-btn {
  margin-top: 16px;
  padding: 10px 20px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.start-new-btn:hover {
  background-color: #45a049;
}

.empty-state-message {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  text-align: center;
  color: #666;
}

.user-details h3 {
  margin: 0 0 4px 0;
  font-size: 16px;
}

.user-details p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.start-new-btn {
  margin-top: 16px;
  padding: 10px 20px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.start-new-btn:hover {
  background-color: #45a049;
}

.empty-state-message {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  text-align: center;
  color: #666;
}
</style>
