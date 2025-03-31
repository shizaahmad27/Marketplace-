<script setup lang="ts">
import { RouterView } from 'vue-router'
import Navbar from "@/components/Navbar.vue";
</script>

<template>
  <div id="app">
    <Navbar />
    <div class="content-wrapper">
      <!-- Router view or other content goes here -->
      <RouterView />
    </div>
  </div>
</template>

<style>

@media (min-width: 1024px) {
  header {
    display: flex;
    place-items: center;
    padding-right: calc(var(--section-gap) / 2);
  }
  .content-wrapper {
    max-width: 1280px;
    margin: 0 auto;
    padding: 2rem;
  }
  #app{
    position: relative;
  }
}
</style>
