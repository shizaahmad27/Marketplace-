<script setup lang="ts">
import { defineProps } from 'vue';
import { useRouter } from 'vue-router';
import type { Item } from '@/types/types';

const props = defineProps<{
  items: Item[];
}>();

const router = useRouter();

const goToItemView = (itemId: number) => {
  router.push({ name: 'item-view', params: { id: itemId } });
};
</script>

<template>
  <div v-if="items.length > 0" class="items-grid">
    <div
      v-for="item in items"
      :key="item.id"
      class="item-card"
      @click="goToItemView(item.id)"
    >
      <!-- If the image is base64 -->
      <img
        v-if="item.imageUrl.startsWith('data:image')"
        :src="item.imageUrl"
        alt="Base64 Image"
        class="item-image"
      />
      <!-- Else, use the regular image -->
      <img
        v-else
        :src="item.imageUrl"
        alt="Product Image"
        class="item-image"
      />
      <h2>{{ item.title }}</h2>
      <p>{{ item.price }} kr</p>
      <p>{{ item.category.name }}</p> <!-- Example of displaying the category -->
    </div>
  </div>

  <p v-else>No items found in this category.</p>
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
  cursor: pointer;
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
