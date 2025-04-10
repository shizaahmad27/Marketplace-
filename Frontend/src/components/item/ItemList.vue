<!-- Updates to ItemList.vue -->
<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { useImageStore } from "@/stores/imageStore";
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { Item } from "@/types/types";
import { useI18n } from "vue-i18n";
import { translateText } from '@/services/translation/translationService';
import ItemReservationTimer from './ItemReservationTimer.vue'; // Import the timer component

const router = useRouter();
const imageStore = useImageStore();
const authStore = useAuthStore();
const { t, locale } = useI18n();
const translatedNames = ref<Record<number, string>>({});

// Component props definition
const props = defineProps({
  // Array of items to display in the grid/list
  items: {
    type: Array as () => Item[],
    required: true
  },
  // Number of items to show per page (defaults to 12)
  defaultItemsPerPage: {
    type: Number,
    default: 12
  },
  // Whether to show status indicators (Available, Reserved, Sold)
  showStatusIndicators: {
    type: Boolean,
    default: false
  },
  // Whether to show pagination controls
  showPagination: {
    type: Boolean,
    default: true
  },
  // Display mode: 'card' (grid) or 'list' view
  display: {
    type: String,
    default: 'card'
  },
  // Whether to show reservation timers
  showReservationTimers: {
    type: Boolean,
    default: false
  },
  // Test mode for faster reservation expiry
  testMode: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['itemUpdated']);

// Pagination state management
const currentPage = ref(1);
const selectedItemsPerPage = ref(props.defaultItemsPerPage || 12);
const itemsPerPage = computed(() => selectedItemsPerPage.value);

// Calculate total number of pages based on item count and items per page
const totalPages = computed(() => Math.ceil(props.items.length / itemsPerPage.value));

// Get the items for the current page only
const paginatedItems = computed(() => {
  const startIndex = (currentPage.value - 1) * itemsPerPage.value;
  const endIndex = startIndex + itemsPerPage.value;
  return props.items.slice(startIndex, endIndex);
});

// Function to translate item names
const translateItemNames = async (targetLanguage: string) => {
  try {
    // Only translate if not using English
    if (targetLanguage !== 'en') {
      const translations: Record<number, string> = {};

      // Translate names for all visible items
      for (const item of paginatedItems.value) {
        if (item.id && item.name) {
          translations[item.id] = await translateText(item.name, targetLanguage);
        }
      }

      translatedNames.value = translations;
    } else {
      // Reset translations for English
      translatedNames.value = {};
    }
  } catch (error) {
    console.error('Error translating item names:', error);
    translatedNames.value = {};
  }
};

// Check if an item is reserved by the current logged-in user
const isReservedByCurrentUser = (item: Item) => {
  const currentUserId = authStore.user?.id;
  return (item.status === 'RESERVED' && item.buyer && item.buyer.id === currentUserId);
};

// Handle reservation expiration
const handleReservationExpired = (itemId: number) => {
  // Emit event to parent component to refresh data
  emit('itemUpdated', itemId);
};

// Reset to page 1 when the items array changes (e.g., after filtering)
watch(() => props.items, () => {
  currentPage.value = 1;
  translateItemNames(locale.value);
}, { deep: true });

// Reset to page 1 when items per page selection changes
watch(selectedItemsPerPage, () => {
  currentPage.value = 1;
});

// Update translations when language changes
watch(() => locale.value, (newLocale) => {
  translateItemNames(newLocale);
});

// Update translations when paginated items change
watch(() => paginatedItems.value, () => {
  translateItemNames(locale.value);
}, { deep: true });

// Prepare display images for all items - either from the image store or a placeholder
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
});

// Helper function to get the correct image for a specific item
function getImage(itemId: number) {
  return displayImages.value.find((image) => image.itemId === itemId);
}

// Navigation function to view item details
const goToItem = (id: number) => {
  router.push(`/item/${id}`);
}

// Pagination navigation functions
const nextPage = () => {
  if (currentPage.value < totalPages.value) {
    currentPage.value++;
  }
}

const prevPage = () => {
  if (currentPage.value > 1) {
    currentPage.value--;
  }
}

const goToPage = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
  }
}
// Helper function to determine the CSS class for status badges
const getStatusClass = (item: Item) => {
  // First check if the item is archived
  if (item.archived) return 'status-archived';

  if (!item.status) return '';

  const normalizedStatus = item.status.toLowerCase();

  if (normalizedStatus === 'sold') return 'status-sold';

  if (normalizedStatus === 'reserved') {
    // Different styling for items reserved by current user vs. others
    return isReservedByCurrentUser(item) ? 'status-reserved-by-me' : 'status-reserved';
  }

  return 'status-available';
};

// Helper function to get the display text for status badges
const getStatusText = (item: Item) => {
  // First check if the item is archived
  if (item.archived) return 'Archived';

  if (!item.status) return '';

  const normalizedStatus = item.status.toLowerCase();

  if (normalizedStatus === 'sold') return 'Sold';

  if (normalizedStatus === 'reserved') {
    // Different text for items reserved by current user vs. others
    return isReservedByCurrentUser(item) ? 'Reserved by you' : 'Reserved';
  }

  return 'Available';
};
</script>

<template>
  <!-- Main items grid/list container -->
  <div v-if="items.length > 0" class="items-grid">
    <!-- Loop through paginated items -->
    <div
      v-for="item in paginatedItems"
      :key="item.id"
      :class="[
        // Apply different styling based on display mode (card/list)
        props.display === 'card' ? 'item-card' : 'item-list-element',
        // Apply 'unavailable' styling for sold or reserved items (except those reserved by current user)
        showStatusIndicators && (item.status === 'SOLD' || (item.status === 'RESERVED' && !isReservedByCurrentUser(item))) ? 'item-unavailable' : ''
      ]"
      @click="goToItem(item.id)"
    >
      <!-- Status badge (only shown when showStatusIndicators is true) -->
      <div
        v-if="showStatusIndicators && item.status"
        class="item-status-badge"
        :class="getStatusClass(item)"
      >
        {{ getStatusText(item) }}
      </div>

      <!-- Action buttons (like archive) if provided in the item data -->
      <div v-if="item.actions && item.actions.length" class="item-actions">
        <button
          v-for="(action, index) in item.actions"
          :key="index"
          :class="action?.class"
          @click.stop="action?.onClick"
          :title="action?.label"
        >
          <i :class="action?.icon"></i>
        </button>
      </div>

      <!-- Image container with responsive aspect ratio -->
      <div class="image-container">
        <!-- Display base64 image if available -->
        <img
          v-if="getImage(item.id)?.imageUrl.startsWith('data:image')"
          :src="getImage(item.id)?.imageUrl"
          alt="Base64 Image"
          class="item-image"
        />
        <!-- Otherwise display regular image or placeholder -->
        <img
          v-else
          :src="getImage(item.id)?.imageUrl"
          alt="Product Image"
          class="item-image"
        />
      </div>

      <!-- Item information container -->
      <div class="info-container">
        <h2 class="item-title">{{ translatedNames[item.id] || item.name }}</h2>
        <p class="item-price">{{ item.price }} kr</p>

        <!-- Reservation Timer (only for items reserved by current user) -->
        <ItemReservationTimer
          v-if="showReservationTimers && isReservedByCurrentUser(item)"
          :itemId="item.id"
          :testMode="testMode"
          @reservationExpired="handleReservationExpired"
          class="item-reservation-timer"
        />
      </div>
    </div>
  </div>

  <!-- Pagination Controls - only shown if showPagination is true and if needed -->
  <div class="pagination-container" v-if="showPagination && (totalPages > 1 || items.length > 0)">
    <!-- Items per page selector -->
    <div class="items-per-page-selector">
      <label for="items-per-page">{{ t('pagination.itemsPerPage') }}</label>
      <select
        id="items-per-page"
        v-model="selectedItemsPerPage"
        class="items-per-page-dropdown"
      >
        <option :value="12">12</option>
        <option :value="20">20</option>
        <option :value="40">40</option>
      </select>
    </div>

    <!-- Previous/Next buttons and page numbers -->
    <div class="pagination-controls" v-if="totalPages > 1">
      <button
        @click="prevPage"
        :disabled="currentPage === 1"
        class="pagination-button"
      >
        Previous
      </button>

      <div class="page-numbers">
        <!-- First page button is always shown -->
        <button
          @click="goToPage(1)"
          class="page-number"
          :class="{ active: currentPage === 1 }"
        >
          1
        </button>

        <!-- Show ellipsis if there are many pages before current page -->
        <span v-if="currentPage > 3">...</span>

        <!-- Show pages around current page (current-1, current, current+1) -->
        <template v-for="page in totalPages" :key="page">
          <button
            v-if="page !== 1 && page !== totalPages && page >= currentPage - 1 && page <= currentPage + 1"
            @click="goToPage(page)"
            class="page-number"
            :class="{ active: currentPage === page }"
          >
            {{ page }}
          </button>
        </template>

        <!-- Show ellipsis if there are many pages after current page -->
        <span v-if="currentPage < totalPages - 2">...</span>

        <!-- Last page button is shown if we have more than 1 page -->
        <button
          v-if="totalPages > 1"
          @click="goToPage(totalPages)"
          class="page-number"
          :class="{ active: currentPage === totalPages }"
        >
          {{ totalPages }}
        </button>
      </div>

      <button
        @click="nextPage"
        :disabled="currentPage === totalPages"
        class="pagination-button"
      >
        Next
      </button>
    </div>

    <!-- Pagination information text showing current range and total -->
    <div class="pagination-info" v-if="items.length > 0">
      {{ t('pagination.showing') }}
      {{ (currentPage - 1) * itemsPerPage + 1 }}-{{ Math.min(currentPage * itemsPerPage, items.length) }}
      {{ t('pagination.of') }} {{ items.length }} {{ t('pagination.items') }}
    </div>
  </div>

  <!-- Message shown when no items are available -->
  <p v-if="items.length === 0">{{ t('messages.noItems') }}</p>
</template>

<style scoped>

.status-available {
  background-color: #0366d6;
  color: white;
}

.status-reserved {
  background-color: #e65100;
  color: white;
}

.status-reserved-by-me {
  background-color: #2e7d32;
  color: white;
  border: 1px solid #2e7d32;
}

.status-sold {
  background-color: #2e7d32;
  color: white;
}

.status-archived {
  background-color: #e17014;
  color: white;
}

.display-button {
  margin-top: 20px;
  transition: background-color 0.2s, box-shadow 0.2s;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.display-button:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-top: 20px;
}

.item-card {
  border: 1px solid #ddd;
  padding: 10px;
  border-radius: 20px;
  background: #fff;
  transition: transform 0.2s;
  width: 100%;
  display: flex;
  flex-direction: column;
  grid-column: span 1;
  position: relative;
  overflow: hidden;
  height: auto;
}

.item-list-element {
  border: 1px solid #ddd;
  border-radius: 8px;
  background: #fff;
  transition: transform 0.2s;
  height: auto;
  display: grid;
  grid-template-columns: 150px 1fr;
  padding: 15px;
  gap: 20px;
  align-items: center;
  position: relative;
  grid-column: 1 / -1;
}

.item-card:hover {
  transform: scale(1.05);
}

.image-container {
  width: 100%;
  padding-top: 75%;
  position: relative;
  overflow: hidden;
  border-radius: 5px;
  margin-bottom: 12px;
}

.item-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: contain;
  border-radius: 5px;
  transition: transform 0.3s ease;
}

.item-card:hover .item-image {
  transform: scale(1.05);
}

.info-container {
  width: 100%;
  padding: 8px 0;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.item-title {
  font-size: 1.2rem;
  margin: 0;
  padding: 0;
  text-overflow: ellipsis;
  overflow: hidden;
  white-space: nowrap;
  width: 100%;
}

.item-price {
  font-size: 1rem;
  margin: 8px 0 0 0;
  padding: 0;
  font-weight: bold;
}

.item-reservation-timer {
  margin-top: 8px;
}

.pagination-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 20px;
  gap: 15px;
}

.pagination-controls {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
}

.pagination-button {
  padding: 8px 12px;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.pagination-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-button:hover:not(:disabled) {
  background-color: #e0e0e0;
}

.page-numbers {
  display: flex;
  gap: 5px;
  align-items: center;
}

.page-number {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  background-color: #f5f5f5;
}

.page-number.active {
  background-color: #3498db;
  color: white;
}

.page-number:hover:not(.active) {
  background-color: #e0e0e0;
}

.pagination-info {
  text-align: center;
  font-size: 14px;
  color: #666;
}

.items-per-page-selector {
  display: flex;
  align-items: center;
  gap: 8px;
}

.items-per-page-dropdown {
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #f5f5f5;
  font-size: 14px;
  cursor: pointer;
}

.items-per-page-dropdown:hover {
  background-color: #e0e0e0;
}

.items-per-page-dropdown:focus {
  outline: none;
  background-color: #7fc3f1;
}

.item-status-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  z-index: 5;
}

.status-available {
  background-color: #0366d6;
  color: white;
}

.status-reserved {
  background-color: #e65100;
  color: white;
}

.status-reserved-by-me {
  background-color: #2e7d32;
  color: white;
  border: 1px solid #2e7d32;
}

.status-sold {
  background-color: #2e7d32;
  color: white;
}

.item-unavailable {
  opacity: 0.7;
}

.item-unavailable::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(255, 255, 255, 0.1);
  pointer-events: none;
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

.item-status-badge + .item-actions {
  top: 40px;
}

@media (max-width: 1200px) {
  .items-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 900px) {
  .items-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .items-grid {
    grid-template-columns: repeat(1, 1fr);
  }

  .item-list-element {
    grid-template-columns: 100px 1fr;
  }

  .item-title {
    font-size: 1rem;
  }

  .pagination-container {
    gap: 10px;
  }

  .pagination-controls {
    flex-direction: column;
    gap: 5px;
  }

  .pagination-info {
    font-size: 12px;
  }

  .items-per-page-selector {
    flex-direction: column;
    align-items: flex-start;
    width: 100%;
    max-width: 150px;
  }
}
</style>
