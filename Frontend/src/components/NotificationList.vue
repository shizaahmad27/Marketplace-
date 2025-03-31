<template>
  <div class="notifications-modal">
    <h2>Notifications</h2>
    <ul>
      <li v-for="(notification, index) in notifications" :key="index">
        {{ notification.text }}
      </li>
    </ul>
    <button @click="closeNotifications">Close</button>
  </div>
</template>

<script setup lang="ts">
import { defineEmits, ref } from 'vue';

const emit = defineEmits(['close']);

const notifications = ref([
  { text: 'Message from Buyer' },
  { text: 'Message from Seller' },
  { text: 'System Update Available' },
]);

const closeNotifications = () => {
  emit('close');
};
</script>

<style scoped>
.notifications-modal {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
  color: white;
}

.notifications-modal h2 {
  margin-bottom: 1rem;
}

.notifications-modal ul {
  list-style-type: none;
  padding: 0;
}

.notifications-modal li {
  margin: 0.5rem 0;
}

.notifications-modal button {
  margin-top: 1rem;
  padding: 0.5rem 1rem;
  background-color: #f0f0f0;
  border: none;
  cursor: pointer;
}
</style>
