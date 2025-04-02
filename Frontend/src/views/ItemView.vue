<script lang="ts" setup>
import { ref, computed, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { useItemStore } from '@/stores/itemStore';
import { useImageStore } from '@/stores/imageStore';

// Get the current route to extract the item ID
const route = useRoute();

// Get your Pinia stores
const itemStore = useItemStore();
const imageStore = useImageStore();

// Retrieve all items from the store
const items = computed(() => itemStore.items);

// Compute the item to display by filtering the items array using the route param (e.g. /item/123)
const item = computed(() => {
  const itemId = Number(route.params.id);
  return items.value.find((i) => i.id === itemId) || null;
});

// Image-related reactive references
const liked = ref(false);
const selectedImageIndex = ref(0);
const newImageFile = ref<File | null>(null);

// Get images from your image store
const images = computed(() => imageStore.images);

// Compute the URL string for the currently selected image.
// Convert the File object (stored in image.image) to an object URL.
const selectedImage = computed(() => {
  const currentImage = images.value[selectedImageIndex.value];
  if (currentImage && currentImage.image instanceof File) {
    return URL.createObjectURL(currentImage.image);
  }
  return '';
});

// Toggle "like" state
const toggleLike = () => {
  liked.value = !liked.value;
};

// Navigate images
const nextImage = () => {
  if (selectedImageIndex.value < images.value.length - 1) {
    selectedImageIndex.value++;
  }
};

const prevImage = () => {
  if (selectedImageIndex.value > 0) {
    selectedImageIndex.value--;
  }
};

// Handle image file selection and upload
const handleImageUpload = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files[0]) {
    newImageFile.value = target.files[0];
    uploadImage();
  }
};

const uploadImage = async () => {
  if (!newImageFile.value || !item.value) return;

  if (!(newImageFile.value instanceof File)) {
    console.error('newImageFile is not a valid File');
    return;
  }

  try {
    // Create image data payload
    const imageData = {
      image: newImageFile.value,
      item: item.value,
    };

    // Call the image store action (or service directly if you prefer)
    await imageStore.addImage(imageData);
    alert('Image uploaded successfully');
    await imageStore.fetchImages();
  } catch (error) {
    console.error('Image upload failed:', error);
  }
};

// On component mount, fetch all items and images
onMounted(async () => {
  await itemStore.fetchItems();
  await imageStore.fetchImages();
});
</script>

<template>
  <div class="item-view-container" v-if="item">
    <!-- Image Gallery -->
    <div class="image-gallery">
      <button @click="prevImage" :disabled="selectedImageIndex === 0">&#9664;</button>
      <img :src="selectedImage" :alt="item.name" class="item-image" />
      <button @click="nextImage" :disabled="selectedImageIndex === images.length - 1">&#9654;</button>
    </div>

    <!-- Image Upload -->
    <input type="file" @change="handleImageUpload" accept="image/*" />

    <!-- Item Details -->
    <h1 class="item-title">{{ item.name }}</h1>
    <p class="item-description">{{ item.briefDescription }}</p>
    <p class="item-price">${{ item.price }}</p>
    <p class="item-location">
      📍 {{ item.location ? `${item.location.latitude}, ${item.location.longitude}` : 'Location not available' }}
    </p>

    <!-- Action Buttons -->
    <div class="buttons">
      <button @click="toggleLike" class="like-button">
        <i :class="liked ? 'fas fa-heart' : 'far fa-heart'"></i>
        <span v-if="liked"> Liked</span>
        <span v-else> Like</span>
      </button>
      <button class="buy-button">
        <i class="fas fa-shopping-cart"></i> Buy Now
      </button>
      <button class="message-button">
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
}

.item-image {
  width: 100%;
  height: 400px;
  object-fit: cover;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.item-title {
  font-size: 24px;
  margin: 10px 0;
}

.item-description,
.item-price,
.item-location {
  margin: 5px 0;
}

.buttons {
  margin-top: 20px;
}
</style>
