<script setup lang="ts">
import {useRoute, useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import NotificationList from './NotificationList.vue';
import LanguageSelector from './LanguageSelector.vue';
import { ref, computed, onMounted, onBeforeUnmount } from 'vue';
import { notificationService } from '@/services/notificationService';
import { CustomNotification } from "@/types/types";
import { useAuthStore } from '@/stores/auth';
import { Camera } from 'lucide-vue-next';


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


const fetchNotifications = async () => {
  try {
    notifications.value = await notificationService.getNotifications();
  } catch (error) {
    console.error('Error fetching notifications:', error);
  }
};
const toggleMenu = () => {
  isMenuOpen.value = !isMenuOpen.value;
};

const goToHomePage = () => {
  router.push({ name: 'home' });
  isMenuOpen.value = false;
};

const isHomeRoute = computed(() => route.name === 'home');

const isNewItemRoute = computed(() => route.name === 'new-item');
const isMessageRoute = computed(() => route.name === 'message');
const isUserProfileRoute = computed(() => route.name === 'user-profile');
const isLoginRoute = computed(() => route.name === 'login');

const goToMessagePage = () => {
  router.push({ name: 'message' });
  isMenuOpen.value = false;
};

const goToNewItemPage = () => {
  router.push({ name: 'new-item' });
  isMenuOpen.value = false;
};

const goToUserProfilePage = () => {
  router.push({ name: 'user-profile' });
  isMenuOpen.value = false;
};

const goToLoginPage = () => {
  router.push({ name: 'login' });
  isMenuOpen.value = false;
};

// Poll for notifications
onMounted(() => {
  fetchNotifications();
  const interval = setInterval(fetchNotifications, 60000);
  onBeforeUnmount(() => clearInterval(interval));
});

const unreadCount = computed(() => {
  return notifications.value.filter(n => n.unread).length;
});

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
      <button
        class="home-button"
        :class="{ 'active': isHomeRoute }"
        @click="goToHomePage"
      >
        <i class="fas fa-home"></i>
        <span class="button-text">{{ t('navbar.home') }}</span>
      </button>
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
          <img src="/icons/bell.png" alt="Bell Icon" class="bell-icon" />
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
        <img src="/icons/plus.png" alt="Plus Icon" class="plus-icon" />
        <span class="button-text">{{ t('navbar.newPost') }}</span>
      </button>
      <button
        class="style-button"
        :class="{ 'active': isMessageRoute }"
        @click="goToMessagePage">
        <img src="/icons/message.png" alt="Message Icon" class="message-icon" />
        <span class="button-text">{{ t('navbar.messages') }}</span>
      </button>
      <button
        class="style-button"
        :class="{ 'active': isUserProfileRoute }"
        @click="goToUserProfilePage">
        <img src="/icons/user.png" alt="User Icon" class="user-icon" />
        <span class="button-text">{{ t('navbar.profile') }}</span>
      </button>

      <button
        v-if="!authStore.token"
        class="style-button"
        :class="{ 'active': isLoginRoute }"
        @click="goToLoginPage">
        <i class="fas fa-sign-in-alt"></i>
        <span class="button-text">{{ t('navbar.login') }}</span>
      </button>
      <div class="style-button language-nav-button">
        <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-globe-icon lucide-globe"><circle cx="12" cy="12" r="10"/><path d="M12 2a14.5 14.5 0 0 0 0 20 14.5 14.5 0 0 0 0-20"/><path d="M2 12h20"/></svg>
        <LanguageSelector class="desktop-language-selector" />
      </div>
    </div>

    <div class="mobile-menu" :class="{ 'menu-open': isMenuOpen }">
      <button class="style-button" @click="toggleNotifications">
        <i class="fas fa-bell"></i>
        <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount }}</span>
      </button>
      <NotificationList
        v-if="showNotifications"
        @close="showNotifications = false"
      />
      <button class="style-button" @click="goToNewItemPage">
        <i class="fas fa-plus"></i>
        <span>{{ t('navbar.newPost') }}</span>
      </button>
      <button class="style-button" @click="goToMessagePage">
        <i class="fas fa-message"></i>
        <span>{{ t('navbar.messages') }}</span>
      </button>
      <button class="style-button" @click="goToUserProfilePage">
        <i class="fas fa-user"></i>
        <span>{{ t('navbar.profile') }}</span>
      </button>

      <button
        v-if="!authStore.token"
        class="style-button"
        @click="goToLoginPage">
        <i class="fas fa-sign-in-alt"></i>
        <span>{{ t('navbar.login') }}</span>
      </button>

      <div class="style-button language-nav-button">
        <i class="fas fa-globe"></i>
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

.notification-wrapper {
  position: relative;
  display: inline-block;
}

.notification-dropdown {
  position: absolute;
  top: 100%;
  left: 0;
  background-color: #fff;
  box-shadow: 0px 4px 10px rgba(0, 0, 0, 0.1);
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

.navbar-left .home-button {
  display: flex;
  align-items: center;
  padding: 10px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s ease;
  background-color: #7fc3f1;
}
.navbar-left .home-button:hover {
  background-color: #3498db;
  color: white;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
}
</style>
