<script setup lang="ts">

const props = defineProps<{
  items: Array<{ id: number; title: string; imageUrl: string }>
}>()
</script>

<template>
  <div v-if="items.length > 0" class="items-grid">
    <div v-for="item in items" :key="item.id" class="item-card">
      <img
          v-if="item.imageUrl.startsWith('data:image')"
          :src="item.imageUrl"
          alt="Base64 Image"
          class="item-image"
      />
      <img
          v-else
          :src="item.imageUrl"
          alt="Product Image"
          class="item-image"
      />
      <h2>{{ item.title }}</h2>
    </div>
  </div>

  <p v-else>Ingen items funnet i denne kategorien.</p>
</template>

<style scoped>

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-top: 20px;
}

.item-card {
  border: 1px solid #ddd;
  padding: 10px;
  border-radius: 8px;
  background: #fff;
  transition: transform 0.2s;
}

.item-card:hover {
  transform: scale(1.05);
}

.item-image {
  max-width: 100%;
  height: auto;
  border-radius: 5px;
}
</style>
