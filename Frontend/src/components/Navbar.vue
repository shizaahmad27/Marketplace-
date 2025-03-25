<script setup lang="ts">
import { useRouter } from 'vue-router'; // Import the useRouter hook

// Component name definition with defineOptions (Vue 3.3+)
defineOptions({
  name: 'Navbar',
});

// Use the router in the setup function
const router = useRouter();

// Function to navigate to the Home page
const goToHomePage = () => {
  router.push({ name: 'home' }); // Navigate to the Home route
};

// If you need another navigation function (for example, Messages page), you can add it here
const goToMessagePage = () => {
  router.push({ name: 'message' }); // Navigate to the Messages route
};
const goToNewItemPage = () => {
  router.push({ name: 'new-item' }); // Navigate to the Messages route
};

const goToUserProfilePage = () => {
  router.push({ name: 'user-profile' }); // Navigate to the Messages route
};
</script>

<template>
  <nav class="navbar">
    <div class="navbar-left">
      <button class="nav-button" @click="goToHomePage">
        <i class="fas fa-home"></i>
        <span>Home</span>
      </button>
    </div>
    <div class="navbar-right">
      <button class="nav-button">
        <i class="fas fa-bell"></i>
        <span>Notifications</span>
      </button>
      <button class="nav-button" @click="goToNewItemPage">
        <i class="fas fa-plus"></i>
        <span>New post</span>
      </button>
      <button class="nav-button" @click="goToMessagePage">
        <i class="fas fa-message"></i>
        <span>Messages</span>
      </button>
      <button class="nav-button" @click="goToUserProfilePage">
        <i class="fas fa-user"></i>
        <span>Profile</span>
      </button>
    </div>
  </nav>
</template>

<style>
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem;
  background-color: var(--color-background);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
</style>
