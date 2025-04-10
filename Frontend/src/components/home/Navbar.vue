<script setup lang="ts">
/**
 * Navbar.vue
 * Navigation bar component for the application.
 * Includes links to home, new item, messages, user profile, login,
 * notification dropdown and language selector.
 */
import {useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import NotificationList from './NotificationList.vue';
import LanguageSelector from './LanguageSelector.vue';
import { ref, computed, onMounted, onBeforeUnmount } from 'vue';
import { notificationService } from '@/services/notification/notificationService';
import { CustomNotification } from "@/types/types";
import { useAuthStore } from '@/stores/auth';
import { House, Bell, Plus, MessageSquare, User, Globe, LogIn } from 'lucide-vue-next';


defineOptions({
  name: 'Navbar',
});

const router = useRouter();
const route = useRoute();
const { t } = useI18n();
const isMenuOpen = ref(false);
const isNotificationsVisible = ref(false);
const showNotifications = ref(false);
const notifications = ref<CustomNotification[]>([]);
const authStore = useAuthStore();


// Fetches notifications from the notification service
const fetchNotifications = async () => {
  try {
    // notifications.value = await notificationService.getNotifications();
  } catch (error) {
    console.error('Error fetching notifications:', error);
  }
};

// Toggles the mobile menu open/closed state
const toggleMenu = () => {
  isMenuOpen.value = !isMenuOpen.value;
};

// Navigates to the home page and closes the mobile menu
const goToHomePage = () => {
  router.push({ name: 'home' });
  isMenuOpen.value = false;
};

// Computed properties to determine the current active route
const isHomeRoute = computed(() => route.name === 'home');
const isNewItemRoute = computed(() => route.name === 'new-item');
const isMessageRoute = computed(() => route.name === 'message');
const isUserProfileRoute = computed(() => route.name === 'user-profile');
const isLoginRoute = computed(() => route.name === 'login');

// Navigates to the message page and closes the mobile menu
const goToMessagePage = () => {
  router.push({ name: 'message' });
  isMenuOpen.value = false;
};

// Navigates to the new item creation page and closes the mobile menu
const goToNewItemPage = () => {
  router.push({ name: 'new-item' });
  isMenuOpen.value = false;
};

// Navigates to the user profile page and closes the mobile menu
const goToUserProfilePage = () => {
  router.push({ name: 'user-profile' });
  isMenuOpen.value = false;
};

// Navigates to the login page and closes the mobile menu
const goToLoginPage = () => {
  router.push({ name: 'login' });
  isMenuOpen.value = false;
};

// Sets up notification polling when component is mounted
// and cleans up the interval when component is unmounted
onMounted(() => {
  fetchNotifications();
  const interval = setInterval(fetchNotifications, 60000);
  onBeforeUnmount(() => clearInterval(interval));
});

// Computes the count of unread notifications
const unreadCount = computed(() => {
  return notifications.value.filter(n => n.unread).length;
});

// Toggles the notification panel visibility and fetches notifications when opened
const toggleNotifications = () => {
  showNotifications.value = !showNotifications.value;
  if (showNotifications.value) {
    fetchNotifications();
  }
};
</script>

<template>
  <nav class="navbar">
    <div class="navbar-left">
      <div
        class="style-image-container"
        :class="{ 'active': isHomeRoute }"
        @click="goToHomePage"
      >
        <img src="/images/logo/AGAN.png" alt="Home" class="nav-image" />
      </div>
    </div>

    <button class="menu-toggle" @click="toggleMenu">
      <span class="hamburger-icon">
        <span class="bar"></span>
        <span class="bar"></span>
        <span class="bar"></span>
      </span>
    </button>

    <div class="desktop-menu">
      <div class="notification-wrapper">
        <button class="style-button" @click="toggleNotifications">
          <Bell class="notification-icon"/>
          <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount }}</span>
        </button>
        <NotificationList
          v-if="showNotifications"
          @close="showNotifications = false"
          class="notification-dropdown"
        />
      </div>
      <button
        class="style-button"
        :class="{ 'active': isNewItemRoute }"
        @click="goToNewItemPage">
        <Plus class="new-item-icon"/>
        <span class="button-text">{{ t('navbar.newPost') }}</span>
      </button>
      <button
        class="style-button"
        :class="{ 'active': isMessageRoute }"
        @click="goToMessagePage">
        <MessageSquare class="message-icon"/>
        <span class="button-text">{{ t('navbar.messages') }}</span>
      </button>
      <button
        class="style-button"
        :class="{ 'active': isUserProfileRoute }"
        @click="goToUserProfilePage">
        <User class="user-icon"/>
        <span class="button-text">{{ t('navbar.profile') }}</span>
      </button>

      <button
        v-if="!authStore.token"
        class="style-button"
        :class="{ 'active': isLoginRoute }"
        @click="goToLoginPage">
        <LogIn class="login-icon"/>
        <span class="button-text">{{ t('navbar.login') }}</span>
      </button>
      <div class="style-button language-nav-button">
        <Globe class="language-icon"/>
        <LanguageSelector class="desktop-language-selector" />
      </div>
    </div>

    <div class="mobile-menu" :class="{ 'menu-open': isMenuOpen }">
      <button class="style-button" @click="toggleNotifications">
        <Bell class="notification-icon"/>
        <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount }}</span>
      </button>
      <NotificationList
        v-if="showNotifications"
        @close="showNotifications = false"
      />
      <button class="style-button" @click="goToNewItemPage">
        <Plus class="new-item-icon"/>
        <span>{{ t('navbar.newPost') }}</span>
      </button>
      <button class="style-button" @click="goToMessagePage">
        <MessageSquare class="message-icon"/>
        <span>{{ t('navbar.messages') }}</span>
      </button>
      <button class="style-button" @click="goToUserProfilePage">
        <User class="user-icon"/>
        <span>{{ t('navbar.profile') }}</span>
      </button>

      <button
        v-if="!authStore.token"
        class="style-button"
        @click="goToLoginPage">
        <LogIn class="login-icon"/>
        <span>{{ t('navbar.login') }}</span>
      </button>

      <div class="style-button language-nav-button">
        <Globe class="language-icon"/>
        <LanguageSelector class="mobile-language-selector" />
      </div>
    </div>
  </nav>

  <NotificationList v-if="isNotificationsVisible" @close="isNotificationsVisible = false" />
</template>

<style scoped>
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background-color: #FFFFFF;
  position: fixed;
  width: 100%;
  box-sizing: border-box;
  z-index: 9999;
  color: #333333;
}

.navbar-left {
  display: flex;
  align-items: center;
}
.style-image-container {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0.5rem 1rem;
  background-color: transparent;
  border: none;
  border-radius: 4px;
  transition: background-color 0.2s;
  margin-right: 0.5rem;
}

.style-image-container:hover {
  background-color: rgba(0, 0, 0, 0.05);
}

.style-image-container.active {
  background-color: rgba(0, 0, 0, 0.08);
}

.nav-image {
  width: 40px;
  height: 40px;
}

.notification-wrapper {
  position: relative;
  display: inline-block;
}

.notification-dropdown {
  position: absolute;
  top: 100%;
  left: 0;
  background-color: #fff;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
  z-index: 10000;
  min-width: 250px;
  margin-top: 0.5rem;
}

.desktop-menu {
  display: flex;
  align-items: center;
}


.navbar-language-selector :deep() {
  height: 100%;
  display: flex;
  align-items: center;
}

.navbar-language-selector :deep(.language-selector select) {
  font-size: 0.9rem;
  border: none;
  background-color: transparent;
  cursor: pointer;
  border-radius: 4px;
  transition: background-color 0.2s;
  appearance: none;
  -webkit-appearance: none;
  background-image: url("data:image/svg+xml;charset=utf-8,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24'%3E%3Cpath fill='%23333' d='M7 10l5 5 5-5z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 0.5rem center;
  padding: 0.75rem 2rem 0.75rem 1rem;
}

.navbar-language-selector :deep(.language-selector select:hover) {
  background-color: rgba(0, 0, 0, 0.05);
}

.navbar-language-selector :deep(.language-selector select:focus) {
  outline: none;
  background-color: rgba(0, 0, 0, 0.08);
}

.navbar-language-selector :deep() {
  margin-right: 0.5rem;
  font-size: 1.25rem;
  color: #333;
}

.hamburger-icon {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  width: 24px;
  height: 18px;
}

.hamburger-icon .bar {
  width: 100%;
  height: 3px;
  background-color: #333;
  border-radius: 3px;
}

.menu-toggle {
  display: none;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 8px;
  cursor: pointer;
  margin-left: auto;
  z-index: 20;
  transition: background-color 0.2s;
}

.menu-toggle:hover {
  background-color: #e9e9e9;
}

.mobile-menu {
  display: none;
  position: absolute;
  top: 100%;
  right: 0;
  left: 0;
  background-color: #ffffff;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  flex-direction: column;
  max-height: none;
  z-index: 9998;
  overflow-y: visible;
}

.mobile-menu .style-button {
  padding: 1.25rem;
  width: 100%;
  justify-content: flex-start;
  margin: 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  font-size: 1.1rem;
}

.mobile-language-selector :deep(.language-selector select) {
  width: 100%;
}

.mobile-language-selector :deep(.language-selector select) {
  width: 100%;
  font-size: 1rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #f5f5f5;
  appearance: none;
  -webkit-appearance: none;
  background-image: url("data:image/svg+xml;charset=utf-8,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24'%3E%3Cpath fill='%23333' d='M7 10l5 5 5-5z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 0.75rem center;
  padding: 0.75rem 2rem 0.75rem 0.75rem;
}

@media screen and (max-width: 968px) {
  .desktop-menu {
    display: none;
  }

  .menu-toggle {
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .mobile-menu.menu-open {
    display: flex;
    height: auto;
    position: absolute;
    width: 100%;
    top: 100%;
  }
}

@media screen and (max-width: 480px) {
  .navbar-left .button-text {
    display: none;
  }
}
</style>
