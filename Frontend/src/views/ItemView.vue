<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { useItemStore } from '@/stores/itemStore';
import { useImageStore } from '@/stores/imageStore';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';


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


</script>

<template>
  <div v-if="item" class="item-view-container">
    <div class="image-gallery">
      <!-- Display the image for the item -->
      <img :src="imageUrl" :alt="item.name" class="item-image" />
    </div>

    <!-- Item Details -->
    <h1 class="item-title">{{ item.name }}</h1>
    <p class="item-category">
      <strong>Category:</strong> {{ item.seller.id}}
    </p>
    <p class="brief-description">{{ item.briefDescription || 'No description available' }}</p>
    <p class="full-description">{{ item.fullDescription || 'No description available' }}</p>
    <p class="item-price">{{ item.price }}kr</p>
    <p class="item-location">
      📍 {{item.location.city}}
    </p>

    <!-- Action Buttons -->
    <div class="buttons">
      <button class="buy-button">
        <i class="fas fa-shopping-cart"></i> Buy Now
      </button>
      <button class="message-button" @click="contactSeller">
       <i class="fas fa-comment-dots"></i> Message Seller
     </button>
    </div>
  </div>

  <p v-else>Loading item...</p>
</template>

<style scoped>
.item-view-container {
  padding: 20px;
}

.image-gallery {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  height: 60vh;
}

.item-image {
  height: 100%;
  width:auto ;
  object-fit: cover;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.item-title {
  font-size: 24px;
  margin: 10px 0;
}

.brief-description {
  font-size: 16px;
  margin: 10px 0;
}

.full-description {
  font-size: 14px;
  margin: 10px 0;
}

.item-price,
.item-location {
  font-size: 18px;
  margin: 5px 0;
}

.buttons {
  margin-top: 20px;
}
</style>
