<script setup lang="ts">
/**
 * ItemCollection.vue
 * Component to display a collection of items in a grid format.
 */
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useImageStore } from '@/stores/imageStore'
import { Item } from '@/types/types'
import ItemList from '@/components/ItemList.vue'
import ItemList from '@/components/item/ItemList.vue'

interface Props {
  items: Item[]
}

const props = defineProps<Props>()
const imageStore = useImageStore()
const router = useRouter()

// Transform item data to include properly formatted image URLs
const displayImages = computed(() => {
  return props.items.map((item) => {
    const image = imageStore.getImageByItemId(item.id) as any
    const imageUrl = image
      ? `data:${image.fileType};base64,${image.data}`
      : '/images/placeholder/placeholder-image.svg'
    return {
      itemId: item.id,
      imageUrl: imageUrl,
    }
  })
})

// Helper to find image data for a specific item by ID
function getImage(itemId: number) {
  return displayImages.value.find((image) => image.itemId === itemId)
}

// Navigation handler to go to detailed item view
const goToItem = (id: number) => {
  router.push(`/item/${id}`)
}
</script>

<template>
  <ItemList :items="props.items" :defaultItemsPerPage="3" />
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
  cursor: pointer;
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

.no-items {
  text-align: center;
  padding: 20px;
  color: #666;
}

@media (max-width: 768px) {
  .items-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .items-grid {
    grid-template-columns: 1fr;
  }
}
</style>
