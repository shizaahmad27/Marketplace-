<script setup lang="ts">
import { computed } from 'vue';
import { useImageStore } from "@/stores/imageStore";
import { useRouter } from 'vue-router'

const router = useRouter();
const imageStore = useImageStore();

const props = defineProps<{
  items: Array<{ id: number; title: string; price: number;  }>;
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
      <div class="image-container">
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
      </div>
      <div class="info-container">
        <h2 class="item-title">{{item.title}}</h2>
        <p class="item-price">{{item.price}} kr</p>
      </div>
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
  padding: 3%;
  border-radius: 8px;
  background: #fff;
  transition: transform 0.2s;
  width: max(16vw, 16vh);
  height: max(16vw, 16vh);
  display: flex;
  flex-direction: column;
}

.item-card:hover {
  transform: scale(1.05);
}

.image-container {
  width: 100%;
  height: 70%;
  overflow: hidden;
  border-radius: 5px;
  margin-bottom: 8px;
}

.item-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  border-radius: 5px;
}

.info-container {
  width: 100%;
  height: 30%;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.item-title {
  font-size: 1.5rem;
  margin: 0;
  padding: 0;
  text-overflow: ellipsis;
  overflow: hidden;
  white-space: nowrap;
  width: 100%;
}

.item-price {
  font-size: 1rem;
  margin: 4px 0 0 0;
  padding: 0;
}
</style>
