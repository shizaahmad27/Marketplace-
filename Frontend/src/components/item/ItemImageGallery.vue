<script setup lang="ts">
/**
 * ItemImageGallery.vue
 *
 * Image gallery for displaying post photos
 * Shows a main image with prev/next arrows and thumbnails below
 * Handles image loading, keyboard navigation, and fallbacks to placeholders
 * Needs an itemId to load the right images from the imageStore
 */

import {ref, computed, onMounted, watch, onUnmounted} from 'vue';
import { useImageStore } from '@/stores/imageStore';
import { ChevronLeft, ChevronRight } from 'lucide-vue-next';

// Define component props - expects an itemId number to load images for a specific item
const props = defineProps<{
  itemId: number;
}>();

// Initialize the image store to access image-related functions
const imageStore = useImageStore();
// Track the currently displayed image index
const currentIndex = ref(0);
// Store the array of images for the gallery
const images = ref<any[]>([]);
// Loading state to display a spinner while images are being fetched
const isLoading = ref(true);

// Computed property to get the currently selected image
const getCurrentImage = computed(() => {
  // Return a placeholder if no images are available
  if (images.value.length === 0) {
    return { url: '/images/placeholder/placeholder-image.svg' };
  }
  return images.value[currentIndex.value];
});

// Navigate to the previous image in the gallery
const goToPrev = () => {
  if (images.value.length <= 1) return;
  // Circular navigation - go to the last image if at the first image
  currentIndex.value = (currentIndex.value - 1 + images.value.length) % images.value.length;
};

// Navigate to the next image in the gallery
const goToNext = () => {
  if (images.value.length <= 1) return;
  // Circular navigation - go to the first image if at the last image
  currentIndex.value = (currentIndex.value + 1) % images.value.length;
};

// Select a specific image by its index (used by thumbnails)
const selectImage = (index: number) => {
  currentIndex.value = index;
};

// Enable keyboard navigation for the gallery
const handleKeyDown = (e: KeyboardEvent) => {
  if (e.key === 'ArrowLeft') {
    goToPrev();
  } else if (e.key === 'ArrowRight') {
    goToNext();
  }
};

// Helper function to extract the image URL from different image object formats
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

  // Fallback to placeholder if no valid image source is found
  return '/images/placeholder/placeholder-image.svg';
};

// Main function to load images for the current item
const loadImages = async () => {
  isLoading.value = true;
  try {
    console.log('Loading images for item:', props.itemId);
    // Try to get all images for the item
    const allImages = await imageStore.getAllImagesForItem(props.itemId);

    if (allImages && allImages.length > 0) {
      console.log('Loaded images successfully:', allImages.length);
      // Format images for display with consistent structure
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

        // The first image is the primary one
        images.value = [{
          id: primaryImage.id || 1,
          url: imageUrl,
          isPrimary: true
        }];
      } else {
        // No images available, then using placeholder image
        images.value = [{
          id: 1,
          url: '/images/placeholder/placeholder-image.svg',
          isPrimary: true
        }];
      }
    }
  } catch (error) {
    console.error('Error loading images:', error);
    // Fallback to placeholder on error
    images.value = [{
      id: 1,
      url: '/images/placeholder/placeholder-image.svg',
      isPrimary: true
    }];
  } finally {
    // Always set loading to false when done, regardless of success or failure
    isLoading.value = false;
  }
};

// Public method to reload images from outside the component
const reloadImages = () => {
  console.log('Reloading images for item:', props.itemId);
  currentIndex.value = 0;
  loadImages();
};

// Expose methods for parent components to call
defineExpose({
  reloadImages
});

// Initialize component on mount
onMounted(() => {
  loadImages();
  // Add keyboard event listener for left/right arrow navigation
  window.addEventListener('keydown', handleKeyDown);
});

// Watch for changes to the itemId prop and reload images when it changes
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

// Remove event listener when component is unmounted
onUnmounted(() => {
  cleanupListener();
});
</script>

<template>
  <div class="gallery-container">
    <!-- Main image display area -->
    <div class="main-image-container">
      <!-- Show loading spinner while images are being fetched -->
      <div v-if="isLoading" class="loading-spinner"></div>
      <!-- Display the current image when loaded -->
      <img
        v-else
        :src="getCurrentImage.url"
        alt="Product"
        class="main-image"
      />

      <!-- Previous image navigation button (only shown if multiple images) -->
      <button
        v-if="images.length > 1"
        @click="goToPrev"
        class="nav-arrow prev-arrow"
        aria-label="Previous image">
        <ChevronLeft class="left-icon"/>
      </button>

      <!-- Next image navigation button (only shown if multiple images) -->
      <button
        v-if="images.length > 1"
        @click="goToNext"
        class="nav-arrow next-arrow"
        aria-label="Next image">
        <ChevronRight class="right-icon"/>
      </button>

      <!-- Image counter display -->
      <div v-if="images.length > 1" class="image-counter">
        {{ currentIndex + 1 }} / {{ images.length }}
      </div>
    </div>

    <!-- Thumbnails grid for quick navigation between images -->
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
