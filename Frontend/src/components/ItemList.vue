<script setup lang="ts">
import { computed } from 'vue';
import { useImageStore } from "@/stores/imageStore";
import { useRouter } from 'vue-router'

const router = useRouter();
const imageStore = useImageStore();

const props = defineProps<{
  items: Array<{ id: number; title: string; }>
}>();

const displayImages = computed(() => {
  return props.items.map(item => {
    const image = imageStore.getImageByItemId(item.id);
    const imageUrl = image ? `data:${image.fileType};base64,${image.data}` : '/placeholder-image.jpg';
    return {
      itemId: item.id,
      imageUrl: imageUrl
    };
  });
});

function getImage(itemId: number) {
  return displayImages.value.find(image => image.itemId === itemId);
}

const goToItem = (id) => {
  router.push(`/item/${id}`)
}
</script>

<template>
  <div v-if="items.length > 0" class="items-grid">
    <div v-for="item in items" :key="item.id" class="item-card">
      <!-- Find the image that matches the item.id -->
      <img
        v-if="getImage(item.id)?.imageUrl.startsWith('data:image')"
        :src="getImage(item.id)?.imageUrl"
        alt="Base64 Image"
        @click="goToItem(item.id)"
        class="item-image"
      />
      <img
        v-else
        :src="getImage(item.id)?.imageUrl"
        alt="Product Image"
        class="item-image"
      />
      <h2>{{ item.title }}</h2>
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
