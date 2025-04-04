<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { useItemStore } from '@/stores/itemStore';
import { useImageStore } from '@/stores/imageStore';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { bookmarkService } from '@/services/bookmark/bookmarkService';

const router = useRouter();
const authStore = useAuthStore();
const route = useRoute();
const itemStore = useItemStore();
const imageStore = useImageStore();

const itemId = computed(() => Number(route.params.id));

const item = computed(() => itemStore.getItemById(itemId.value));

const imageUrl = computed(() => {
  const image = imageStore.getImageByItemId(itemId.value);
  return image ? `data:${image.fileType};base64,${image.data}` : '/placeholder-image.jpg';
});


const goToItem = (id: number) => {
  router.push(`/item/${id}`);
};

const contactSeller = async () => {
  if (!item.value) return;

  const sellerId = item.value.seller.id; // Make sure property name matches your model

  router.push({
    path: '/message',
    query: {
      userId: sellerId,
      itemId: itemId.value.toString()
    }
  });
};

const bookmarkItem = async () => {
  if (!item.value) return;

  const userId = authStore.userId;
  const itemIdValue = itemId.value;

  try {
    await bookmarkService.bookmarkItem(userId, itemIdValue);
    alert('Item bookmarked successfully!');
  } catch (error) {
    console.error('Error bookmarking item:', error);
    alert('Failed to bookmark the item.');
  }
};

</script>

<template>
  <div v-if="item" class="item-view-container">
    <div class="item-layout">
      <div class="image-gallery">
        <!-- Display the image for the item -->
        <img :src="imageUrl" :alt="item.name" class="item-image" />
      </div>

      <div class="item-details">
        <!-- Item Details -->
        <h1 class="item-title">{{ item.name }}</h1>
        <p class="item-price">{{ item.price }}kr</p>
        <p class="item-location">
          <i class="fas fa-map-marker-alt location-icon"></i> {{item.location.city}}
        </p>
        <p class="item-category">
          <span class="label">Category:</span> {{ item.seller.id}}
        </p>

        <div class="description-container">
          <p class="brief-description">{{ item.briefDescription || 'No description available' }}</p>
          <p class="full-description">{{ item.fullDescription || 'No description available' }}</p>
        </div>

        <!-- Action Buttons -->
        <div class="buttons">
          <button class="buy-button">
            <i class="fas fa-shopping-cart"></i> Buy Now
          </button>
          <button class="message-button" @click="contactSeller">
            <i class="fas fa-comment-dots"></i> Message Seller
          </button>
          <button class="bookmark-button" @click="bookmarkItem">
            <i class="fas fa-bookmark"></i> Bookmark
          </button>
        </div>
      </div>
    </div>
  </div>

  <div v-else class="loading-container">
    <div class="loading-spinner"></div>
    <p>Loading item...</p>
  </div>
</template>

<style scoped>
.item-view-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
  font-family: 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.item-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 30px;
}

@media (min-width: 768px) {
  .item-layout {
    grid-template-columns: 3fr 2fr;
  }
}

.image-gallery {
  background-color: #f8f8f8;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  height: 400px;
}

.item-image {
  max-height: 100%;
  max-width: 100%;
  object-fit: contain;
  border-radius: 8px;
}

.item-details {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.item-title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.item-price {
  font-size: 24px;
  font-weight: 700;
  color: #2b6cb0;
  margin: 0;
}

.item-location {
  font-size: 16px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0;
}

.location-icon {
  color: #2b6cb0;
}

.item-category {
  font-size: 16px;
  margin: 0;
  color: #444;
}

.label {
  font-weight: 600;
}

.description-container {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 16px;
  border: 1px solid #eaeaea;
}

.brief-description {
  font-size: 18px;
  font-weight: 500;
  margin: 0 0 12px 0;
  color: #333;
}

.full-description {
  font-size: 15px;
  line-height: 1.6;
  margin: 0;
  color: #555;
}

.buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 10px;
}

.buy-button, .message-button, .bookmark-button {
  padding: 12px 20px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.2s ease;
  border: none;
}

.buy-button {
  background-color: #2b6cb0;
  color: white;
  flex-grow: 1;
}

.buy-button:hover {
  background-color: #1e4e8c;
}

.message-button {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #ddd;
  flex-grow: 1;
}

.message-button:hover {
  background-color: #e0e0e0;
}

.bookmark-button {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #ddd;
}

.bookmark-button:hover {
  background-color: #e0e0e0;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
  color: #666;
  font-size: 16px;
}

.loading-spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-radius: 50%;
  border-top: 4px solid #2b6cb0;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin-bottom: 12px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
