<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { useImageStore } from "@/stores/imageStore";
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth'; // Add this import
import { Item } from "@/types/types";
import {useI18n} from "vue-i18n";

const router = useRouter();
const imageStore = useImageStore();
const authStore = useAuthStore(); // Add this
const { t } = useI18n();

const props = defineProps({
  items: {
    type: Array as () => Item[],
    required: true
  },
  defaultItemsPerPage: {
    type: Number,
    default: 10
  },
  // Add this prop to control whether to show status indicators
  showStatusIndicators: {
    type: Boolean,
    default: false
  },

  showPagination: {
    type: Boolean,
    default: true
  }
})

// Pagination state
const currentPage = ref(1);
const selectedItemsPerPage = ref(props.defaultItemsPerPage || 10);
const itemsPerPage = computed(() => selectedItemsPerPage.value);

// Calculate total pages
const totalPages = computed(() => Math.ceil(props.items.length / itemsPerPage.value));

// Get current page items
const paginatedItems = computed(() => {
  const startIndex = (currentPage.value - 1) * itemsPerPage.value;
  const endIndex = startIndex + itemsPerPage.value;
  return props.items.slice(startIndex, endIndex);
});

// Add computed property to determine if an item is reserved by current user
const isReservedByCurrentUser = (item: Item) => {
  const currentUserId = authStore.user?.id;

  return (
    (item.buyer && item.buyer.id === currentUserId)
  );
};

// Watch for items changes to reset pagination when data changes
watch(() => props.items, () => {
  currentPage.value = 1;
}, { deep: true });

// Watch for items per page changes and reset to first page
watch(selectedItemsPerPage, () => {
  currentPage.value = 1;
});

const displayImages = computed(() => {
  return props.items.map((item) => {
    const image = imageStore.getImageByItemId(item.id) as any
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

const goToItem = (id: number) => {
  router.push(`/item/${id}`)
}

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

const display = ref('card')

const displayIcon = computed(() => {
  return display.value === 'card' ? 'fa fa-list' : 'fa fa-th-large';
});

const editDisplayCards = () => {
  display.value = display.value === 'card' ? 'list' : 'card';
};

// Modify the status badge helpers to account for current user reservations
const getStatusClass = (item: Item) => {
  if (!item.status) return '';

  const normalizedStatus = item.status.toLowerCase();

  if (normalizedStatus === 'sold') return 'status-sold';

  if (normalizedStatus === 'reserved') {
    // Different styling for items reserved by current user
    return isReservedByCurrentUser(item) ? 'status-reserved-by-me' : 'status-reserved';
  }

  return 'status-available';
};

const getStatusText = (item: Item) => {
  if (!item.status) return '';

  const normalizedStatus = item.status.toLowerCase();

  if (normalizedStatus === 'sold') return 'Sold';

  if (normalizedStatus === 'reserved') {
    // Different text for items reserved by current user
    return isReservedByCurrentUser(item) ? 'Reserved by you' : 'Reserved';
  }

  return 'Available';
};
</script>

<template>
  <button class="style-button display-button" @click="editDisplayCards">
    <i :class="displayIcon"></i>
  </button>
  <div v-if="items.length > 0" class="items-grid">
    <div
      v-for="item in paginatedItems"
      :key="item.id"
      :class="[
        display === 'card' ? 'item-card' : 'item-list-element',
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

      <!-- Action buttons (like archive) -->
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

      <!-- Image container -->
      <div class="image-container">
        <img
          v-if="getImage(item.id)?.imageUrl.startsWith('data:image')"
          :src="getImage(item.id)?.imageUrl"
          alt="Base64 Image"
          class="item-image"
        />
        <img
          v-else
          :src="getImage(item.id)?.imageUrl"
          alt="Product Image"
          class="item-image"
        />
      </div>

      <!-- Item info -->
      <div class="info-container">
        <h2 class="item-title">{{ item.name }}</h2>
        <p class="item-price">{{ item.price }} kr</p>
      </div>
    </div>
  </div>

  <!-- Pagination Controls -->
  <div class="pagination-container" v-if="showPagination && (totalPages > 1 || items.length > 0)">
    <div class="items-per-page-selector">
      <label for="items-per-page">{{ t('pagination.itemsPerPage') }}</label>
      <select
        id="items-per-page"
        v-model="selectedItemsPerPage"
        class="items-per-page-dropdown"
      >
        <option :value="10">10</option>
        <option :value="25">25</option>
        <option :value="50">50</option>
      </select>
    </div>

    <div class="pagination-controls" v-if="totalPages > 1">
      <button
        @click="prevPage"
        :disabled="currentPage === 1"
        class="pagination-button"
      >
        Previous
      </button>

      <div class="page-numbers">
        <!-- First page -->
        <button
          @click="goToPage(1)"
          class="page-number"
          :class="{ active: currentPage === 1 }"
        >
          1
        </button>

        <!-- Ellipsis for many pages -->
        <span v-if="currentPage > 3">...</span>

        <!-- Pages around current page -->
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

        <!-- Ellipsis for many pages -->
        <span v-if="currentPage < totalPages - 2">...</span>

        <!-- Last page if we have more than 1 page -->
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

    <div class="pagination-info" v-if="items.length > 0">
      {{ t('pagination.showing') }}
      {{ (currentPage - 1) * itemsPerPage + 1 }}-{{ Math.min(currentPage * itemsPerPage, items.length) }}
      {{ t('pagination.of') }} {{ items.length }} {{ t('pagination.items') }}
    </div>
  </div>
  <p v-if="items.length === 0">No items found in this category.</p></template>

<style scoped>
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
  position: relative;
  overflow: hidden;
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

/* Pagination Styles */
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
  background-color: #3498db;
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

/* Status badge styling */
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
  background-color: #e3f2fd;
  color: #0366d6;
}

.status-reserved {
  background-color: #fff3e0;
  color: #e65100;
}

/* Add new style for items reserved by current user */
.status-reserved-by-me {
  background-color: #e8f5e9;
  color: #2e7d32;
  border: 1px solid #2e7d32;
}

.status-sold {
  background-color: #e8f5e9;
  color: #2e7d32;
}

/* Apply reduced opacity to unavailable items */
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

/* Adjust the position of action buttons when status badge is present */
.item-status-badge + .item-actions {
  top: 40px;
}

/* Responsive adjustments */
@media (max-width: 600px) {
  .items-grid {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  }

  .item-title {
    font-size: 1.2rem;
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
