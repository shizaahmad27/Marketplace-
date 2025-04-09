<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue';
import { useImageStore } from '@/stores/imageStore';
import { ChevronLeft, ChevronRight } from 'lucide-vue-next';

const props = defineProps<{
  itemId: number;
}>();

const imageStore = useImageStore();
const currentIndex = ref(0);
const images = ref<any[]>([]);
const isLoading = ref(true);

const getCurrentImage = computed(() => {
  if (images.value.length === 0) {
    return { url: '/images/placeholder/placeholder-image.svg' };
  }
  return images.value[currentIndex.value];
});

const goToPrev = () => {
  if (images.value.length <= 1) return;
  currentIndex.value = (currentIndex.value - 1 + images.value.length) % images.value.length;
};

const goToNext = () => {
  if (images.value.length <= 1) return;
  currentIndex.value = (currentIndex.value + 1) % images.value.length;
};

const selectImage = (index: number) => {
  currentIndex.value = index;
};

// Keyboard navigation
const handleKeyDown = (e: KeyboardEvent) => {
  if (e.key === 'ArrowLeft') {
    goToPrev();
  } else if (e.key === 'ArrowRight') {
    goToNext();
  }
};

// Extract image URL from an Image object
const getImageUrl = (image: any): string => {
  // Handle null or undefined image
  if (!image) {
    return '/images/placeholder/placeholder-image.svg';
  }

  // If the image has a data property (base64 encoded data)
  if (image.data && image.fileType) {
    return `data:${image.fileType};base64,${image.data}`;
  }

  // If the image has a direct url property
  if (image.url) {
    return image.url;
  }

  // If there's a file path
  if (image.filePath) {
    return image.filePath;
  }

  // Fallback to placeholder
  return '/images/placeholder/placeholder-image.svg';
};

const loadImages = async () => {
  isLoading.value = true;
  try {
    console.log('Loading images for item:', props.itemId);
    // Try to get all images for the item
    const allImages = await imageStore.getAllImagesForItem(props.itemId);

    if (allImages && allImages.length > 0) {
      console.log('Loaded images successfully:', allImages.length);
      // Format images for display
      images.value = allImages.map(img => ({
        id: img.id,
        url: getImageUrl(img),
        isPrimary: img.primary
      }));

      // Start with primary image if available
      const primaryIndex = images.value.findIndex(img => img.isPrimary);
      if (primaryIndex >= 0) {
        currentIndex.value = primaryIndex;
      } else {
        currentIndex.value = 0;
      }
    } else {
      console.log('No images found, using placeholder');
      // Fallback to just getting the primary image
      const primaryImage = imageStore.getImageByItemId(props.itemId);

      if (primaryImage) {
        // Convert to the format we need
        const imageUrl = getImageUrl(primaryImage);

        // For now, just use this as our first image
        images.value = [{
          id: primaryImage.id || 1,
          url: imageUrl,
          isPrimary: true
        }];
      } else {
        // No images available, use placeholder
        images.value = [{
          id: 1,
          url: '/images/placeholder/placeholder-image.svg',
          isPrimary: true
        }];
      }
    }
  } catch (error) {
    console.error('Error loading images:', error);
    // Fallback to placeholder
    images.value = [{
      id: 1,
      url: '/images/placeholder/placeholder-image.svg',
      isPrimary: true
    }];
  } finally {
    isLoading.value = false;
  }
};

// Reload images when needed
const reloadImages = () => {
  console.log('Reloading images for item:', props.itemId);
  currentIndex.value = 0;
  loadImages();
};

defineExpose({
  reloadImages
});

onMounted(() => {
  loadImages();
  window.addEventListener('keydown', handleKeyDown);
});

watch(() => props.itemId, () => {
  if (props.itemId) {
    currentIndex.value = 0;
    loadImages();
  }
});

// Clean up event listener when component is unmounted
const cleanupListener = () => {
  window.removeEventListener('keydown', handleKeyDown);
};

// This will run when the component is unmounted
onMounted(() => {
  return cleanupListener;
});
</script>

<template>
  <div class="gallery-container">
    <div class="main-image-container">
      <div v-if="isLoading" class="loading-spinner"></div>
      <img
        v-else
        :src="getCurrentImage.url"
        alt="Product image"
        class="main-image"
      />

      <!-- Navigation Arrows (only show if more than one image) -->
      <button
        v-if="images.length > 1"
        @click="goToPrev"
        class="nav-arrow prev-arrow"
        aria-label="Previous image">
        <ChevronLeft class="left-icon"/>
      </button>

      <button
        v-if="images.length > 1"
        @click="goToNext"
        class="nav-arrow next-arrow"
        aria-label="Next image">
        <ChevronRight class="right-icon"/>
      </button>

      <!-- Image counter -->
      <div v-if="images.length > 1" class="image-counter">
        {{ currentIndex + 1 }} / {{ images.length }}
      </div>
    </div>

    <!-- Thumbnails -->
    <div v-if="images.length > 1" class="thumbnails-grid">
      <div
        v-for="(image, index) in images"
        :key="index"
        @click="selectImage(index)"
        :class="['thumbnail', { active: index === currentIndex }]">
        <img :src="image.url" alt="Thumbnail" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.gallery-container {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.main-image-container {
  position: relative;
  width: 100%;
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 8px;
  background-color: white;
}

.main-image {
  max-height: 100%;
  max-width: 100%;
  object-fit: contain;
}

.nav-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.8);
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
}

.nav-arrow:hover {
  background-color: white;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.prev-arrow {
  left: 16px;
}

.next-arrow {
  right: 16px;
}

.image-counter {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  background-color: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 14px;
}

/* Replace the original thumbnails-container with a grid layout */
.thumbnails-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
  padding: 5px 0;
}

.thumbnail {
  width: 100%;
  aspect-ratio: 1 / 1;
  border: 2px solid transparent;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s ease;
}

.thumbnail:hover {
  transform: translateY(-2px);
}

.thumbnail.active {
  border-color: #2b6cb0;
}

.thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.loading-spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-radius: 50%;
  border-top: 4px solid #2b6cb0;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media (max-width: 1200px) {
  .thumbnails-grid {
    grid-template-columns: repeat(5, 1fr);
  }
}

@media (max-width: 992px) {
  .thumbnails-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .main-image-container {
    height: 300px;
  }

  .thumbnails-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .nav-arrow {
    width: 36px;
    height: 36px;
  }
}

@media (max-width: 480px) {
  .thumbnails-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
