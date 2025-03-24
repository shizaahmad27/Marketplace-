<script setup lang="ts">
import Navbar from "../components/Navbar.vue";
</script>

<template>
  <main>
    <Navbar />
    <div class="about">
      <h1>User profile page</h1>
    </div>
  </main>
</template>

<style>
@media (min-width: 1024px) {
  .about {
    min-height: 100vh;
    display: flex;
    align-items: center;
  }
}
</style>
