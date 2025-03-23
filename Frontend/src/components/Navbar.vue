<script setup lang="ts">
// Component name definition with defineOptions (Vue 3.3+)
defineOptions({
  name: 'Navbar',
})
</script>

<template>
  <nav class="navbar">
    <div class="navbar-left">
      <button class="nav-button">
        <i class="fas fa-home"></i>
        <span>Home</span>
      </button>
    </div>
    <div class="navbar-right">
      <button class="nav-button">
        <i class="fas fa-bell"></i>
        <span>Notifications</span>
      </button>
      <button class="nav-button">
        <i class="fas fa-plus"></i>
        <span>New post</span>
      </button>
      <button class="nav-button">
        <i class="fas fa-message"></i>
        <span>Messages</span>
      </button>
      <button class="nav-button">
        <i class="fas fa-user"></i>
        <span>Profile</span>
      </button>
    </div>
  </nav>
</template>
