<script setup lang="ts">
import { useRouter } from 'vue-router';
import { useI18n } from 'vue-i18n';
import NotificationList from './NotificationList.vue';
import LanguageSelector from './LanguageSelector.vue';
import { ref, computed, onMounted, onBeforeUnmount } from 'vue';
import { notificationService, type Notification } from '@/services/notificationService';


defineOptions({
  name: 'Navbar',
});

const router = useRouter();
const { t } = useI18n();
const isMenuOpen = ref(false);
const isNotificationsVisible = ref(false);
const showNotifications = ref(false);
const notifications = ref<Notification[]>([]);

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

const goToMapPage = () => {
  router.push({ name: 'map' });
  isMenuOpen.value = false;
};

// Poll for notifications
onMounted(() => {
  fetchNotifications();
  const interval = setInterval(fetchNotifications, 60000); // Every minute
  onBeforeUnmount(() => clearInterval(interval));
});

const unreadCount = computed(() => {
  return notifications.value.filter(n => n.unread).length;
});

const toggleNotifications = () => {
  showNotifications.value = !showNotifications.value;
  if (showNotifications.value) {
    fetchNotifications(); // Refresh when opening
  }
};
</script>

<template>
  <nav class="navbar">
    <div class="navbar-left">
      <button
        class="nav-button"
        :class="{ 'active': $route.name === 'home' }"
        @click="goToHomePage"
      >
        <i class="fas fa-home"></i>
        <span class="button-text">{{ t('navbar.home') }}</span>
      </button>
    </div>

    <!-- Mobile menu toggle button with prominent icon -->
    <button class="menu-toggle" @click="toggleMenu">
      <span class="hamburger-icon">
        <span class="bar"></span>
        <span class="bar"></span>
        <span class="bar"></span>
      </span>
    </button>

    <!-- Desktop navbar - right side items -->
    <div class="desktop-menu">
      <button class="nav-button" @click="goToMapPage">
        <i class="fas fa-map"></i>
        <span class="button-text">{{ t('navbar.map') }}</span>
      </button>
      <button class="notification-button" @click="toggleNotifications">
        <i class="fas fa-bell"></i>
        <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount }}</span>
      </button>
      <NotificationList
        v-if="showNotifications"
        @close="showNotifications = false"
      />
      <button
        class="nav-button"
        :class="{ 'active': $route.name === 'new-item' }"
        @click="goToNewItemPage">
        <i class="fas fa-plus"></i>
        <span class="button-text">{{ t('navbar.newPost') }}</span>
      </button>
      <button
        class="nav-button"
        :class="{ 'active': $route.name === 'message' }"
        @click="goToMessagePage">
        <i class="fas fa-message"></i>
        <span class="button-text">{{ t('navbar.messages') }}</span>
      </button>
      <button
        class="nav-button"
        :class="{ 'active': $route.name === 'user-profile' }"
        @click="goToUserProfilePage">
        <i class="fas fa-user"></i>
        <span class="button-text">{{ t('navbar.profile') }}</span>
      </button>
      <button
        class="nav-button"
        :class="{ 'active': $route.name === 'login' }"
        @click="goToLoginPage">
        <i class="fas fa-sign-in-alt"></i>
        <span class="button-text">{{ t('navbar.login') }}</span>
      </button>
      <div class="nav-button language-nav-button">
        <i class="fas fa-globe"></i>
        <LanguageSelector class="desktop-language-selector" />
      </div>


    </div>

    <!-- Mobile dropdown menu -->
    <div class="mobile-menu" :class="{ 'menu-open': isMenuOpen }">
      <button class="notification-button" @click="toggleNotifications">
        <i class="fas fa-bell"></i>
        <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount }}</span>
      </button>
      <NotificationList
        v-if="showNotifications"
        @close="showNotifications = false"
      />
      <button class="nav-button" @click="goToNewItemPage">
        <i class="fas fa-plus"></i>
        <span>{{ t('navbar.newPost') }}</span>
      </button>
      <button class="nav-button" @click="goToMessagePage">
        <i class="fas fa-message"></i>
        <span>{{ t('navbar.messages') }}</span>
      </button>
      <button class="nav-button" @click="goToUserProfilePage">
        <i class="fas fa-user"></i>
        <span>{{ t('navbar.profile') }}</span>
      </button>
      <button class="nav-button" @click="goToLoginPage">
        <i class="fas fa-sign-in-alt"></i>
        <span>{{ t('navbar.login') }}</span>
      </button>

      <!-- Language selector in mobile menu -->
      <div class="nav-button language-nav-button">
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
  background-color: #ffffff;
  position: fixed;
  width: 100%;
  box-sizing: border-box;
  z-index: 9999;
}

.navbar-left {
  display: flex;
  align-items: center;
}

.nav-button {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0 0.75rem;
  padding: 0.75rem 1rem;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.9rem;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.nav-button:hover {
  background-color: rgba(0, 0, 0, 0.05);
}

.nav-button.active {
  background-color: rgba(0, 0, 0, 0.08);
  font-weight: 500;
}

.nav-button i {
  font-size: 1.25rem;
}

/* Desktop menu - right side container */
.desktop-menu {
  display: flex;
  align-items: center;
}

/* Language selector wrapper for consistent styling */
.language-wrapper {
  margin: 0 0.75rem;
  display: flex;
  align-items: center;
}

.navbar-language-selector {
  height: 100%;
  display: flex;
  align-items: center;
}

.navbar-language-selector :deep(.language-selector) {
  height: 100%;
  display: flex;
  align-items: center;
}

.navbar-language-selector :deep(.language-selector select) {
  padding: 0.75rem 1rem;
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
  padding-right: 2rem;
}

.navbar-language-selector :deep(.language-selector select:hover) {
  background-color: rgba(0, 0, 0, 0.05);
}

.navbar-language-selector :deep(.language-selector select:focus) {
  outline: none;
  background-color: rgba(0, 0, 0, 0.08);
}

/* Style the globe icon if needed */
.navbar-language-selector :deep(.language-selector i.fas.fa-globe) {
  margin-right: 0.5rem;
  font-size: 1.25rem;
  color: #333;
}

/* Custom hamburger icon */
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

/* Mobile menu toggle button */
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

/* Mobile dropdown menu */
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

.mobile-menu .nav-button {
  padding: 1.25rem;
  width: 100%;
  justify-content: flex-start;
  margin: 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  font-size: 1.1rem;
}

.mobile-language-container {
  padding: 1.25rem;
  border-bottom: 1px solid rgba(0, 0, 0, 0.1);
}

.language-label {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.75rem;
  font-size: 1.1rem;
}

.mobile-language-selector :deep(.language-selector) {
  width: 100%;
}

.mobile-language-selector :deep(.language-selector select) {
  width: 100%;
  padding: 0.75rem;
  font-size: 1rem;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #f5f5f5;
  appearance: none;
  -webkit-appearance: none;
  background-image: url("data:image/svg+xml;charset=utf-8,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' viewBox='0 0 24 24'%3E%3Cpath fill='%23333' d='M7 10l5 5 5-5z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 0.75rem center;
  padding-right: 2rem;
}

/* Responsive styles */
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
