<script setup lang="ts">
import { computed, ref } from 'vue'
import { useImageStore } from '@/stores/imageStore'
import { useRouter } from 'vue-router'

const router = useRouter()
const imageStore = useImageStore()

const props = defineProps<{
  items: Array<{ id: number; title: string; price: number }>
}>()

const displayImages = computed(() => {
  return props.items.map((item) => {
    const image = imageStore.getImageByItemId(item.id)
    const imageUrl = image
      ? `data:${image.fileType};base64,${image.data}`
      : '/placeholder-image.jpg'
    return {
      itemId: item.id,
      imageUrl: imageUrl,
    }
  })
})

function getImage(itemId: number) {
  return displayImages.value.find((image) => image.itemId === itemId)
}

const goToItem = (id) => {
  router.push(`/item/${id}`)
}
const display = ref('card') // or 'list', depending on your needs

const editDisplayCards = () => {
  if (display.value === 'card') {
    display.value = 'list'
  } else {
    display.value = 'card'
  }
}
</script>

<template>
  <div class="display-button-container">
    <button class="display" @click="editDisplayCards">{{ display }}</button>
  </div>
  <div v-if="items.length > 0" class="items-grid">
    <div
      v-for="item in items"
      :key="item.id"
      :class="display === 'card' ? 'item-card' : 'item-list-element'"
    >
      <!-- Action buttons (like archive) -->
      <div v-if="item.actions && item.actions.length" class="item-actions">
        <button
          v-for="(action, index) in item.actions"
          :key="index"
          :class="action.class"
          @click.stop="action.onClick"
          :title="action.label"
        >
          <i :class="action.icon"></i>
        </button>
      </div>

      <!-- Image container -->
      <div class="image-container">
        <img
          v-if="getImage(item.id)?.imageUrl.startsWith('data:image')"
          :src="getImage(item.id)?.imageUrl"
          alt="Base64 Image"
          @click="goToItem(item.id)"
          class="item-image"
        />
        <img v-else :src="getImage(item.id)?.imageUrl" alt="Product Image" class="item-image" />
      </div>

      <!-- Item info -->
      <div class="info-container">
        <h2 class="item-title">{{ item.title }}</h2>
        <p class="item-price">{{ item.price }} kr</p>
      </div>
    </div>
  </div>

  <p v-else>No items found in this category.</p>
</template>
<style scoped>
.items-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-top: 20px;
}

.item-card {
  border: 1px solid #ddd;
  padding: 3%;
  border-radius: 8px;
  background: #fff;
  transition: transform 0.2s;
  width: 90%;
  height: 25vh;
  aspect-ratio: 1 / 1;
  display: flex;
  flex-direction: column;
  grid-column: span 1; /* Takes up 1 column */
}

.item-list-element {
  border: 1px solid #ddd;
  border-radius: 8px;
  background: #fff;
  transition: transform 0.2s;
  height: 25vh;
  display: grid;
  grid-template-columns: 150px 1fr;
  padding: 15px;
  gap: 20px;
  align-items: center;
  position: relative;
  grid-column: 1 / -1; /* Spans all 3 columns */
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
  height: 40%;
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

.item-card {
  position: relative;
}

.item-actions {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 5;
}

.archive-btn {
  background-color: #0056b3;
  color: white;
  border: none;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  opacity: 0.8;
  transition:
    opacity 0.2s,
    background-color 0.2s;
}

.archive-btn:hover {
  opacity: 1;
  background-color: #004494;
}
</style>
