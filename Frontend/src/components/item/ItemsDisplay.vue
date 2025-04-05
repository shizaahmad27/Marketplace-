<script setup lang="ts">
import { ref, defineProps, computed } from 'vue';
import type { Item, Image } from '@/types';

interface ItemDisplayProps {
  items: Item[];
  images?: Record<number, string>;
}

const props = defineProps<ItemDisplayProps>();

const displayMode = ref('grid');

const toggleDisplayMode = () => {
  displayMode.value = displayMode.value === 'grid' ? 'list' : 'grid';
};

const getItemImage = (item: Item) => {
  if (!props.images) return null;
  return props.images[item.id] || null;
};
</script>

<template>
  <div class="item-display-container">
    <div class="display-controls">
      <button
        class="display-button"
        @click="toggleDisplayMode"
        :aria-label="displayMode === 'grid' ? 'Switch to list view' : 'Switch to grid view'"
      >
        <!-- Show list icon when in grid mode -->
        <svg v-if="displayMode === 'grid'" class="list-icon" viewBox="0 0 24 24" width="24" height="24">
          <rect x="3" y="5" width="18" height="2" rx="1"></rect>
          <rect x="3" y="11" width="18" height="2" rx="1"></rect>
          <rect x="3" y="17" width="18" height="2" rx="1"></rect>
        </svg>

        <!-- Show grid icon when in list mode -->
        <svg v-else class="grid-icon" viewBox="0 0 24 24" width="24" height="24">
          <rect x="3" y="3" width="7" height="7" rx="1"></rect>
          <rect x="14" y="3" width="7" height="7" rx="1"></rect>
          <rect x="3" y="14" width="7" height="7" rx="1"></rect>
          <rect x="14" y="14" width="7" height="7" rx="1"></rect>
        </svg>
      </button>
    </div>

    <!-- Grid view (boxes) -->
    <div v-if="displayMode === 'grid'" class="grid-view">
      <div v-for="item in items" :key="item.id" class="grid-item">
        <div class="item-card">
          <div v-if="getItemImage(item)" class="item-image-container">
            <img :src="getItemImage(item)" :alt="item.name" class="item-image" />
          </div>
          <div class="item-info">
            <h3 class="item-title">{{ item.name }}</h3>
            <p class="item-brief">{{ item.briefDescription }}</p>
            <div class="item-details">
              <p class="item-price">{{ item.price }} kr</p>
              <p class="item-location">{{ item.location.city }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- List view -->
    <div v-else class="list-view">
      <div v-for="item in items" :key="item.id" class="list-item">
        <div class="item-row">
          <div class="item-row-left">
            <div v-if="getItemImage(item)" class="item-image-small">
              <img :src="getItemImage(item)" :alt="item.name" />
            </div>
            <div class="item-info-list">
              <h3 class="item-title">{{ item.name }}</h3>
              <p class="item-brief">{{ item.briefDescription }}</p>
            </div>
          </div>
          <div class="item-row-right">
            <p class="item-price">{{ item.price }} kr</p>
            <p class="item-location">{{ item.location.city }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- Empty state -->
    <div v-if="items.length === 0" class="empty-state">
      <p>No items found.</p>
    </div>
  </div>
</template>

<style scoped>
.item-display-container {
  width: 100%;
}

.display-controls {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 1rem;
}

.display-button {
  width: 40px;
  height: 40px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
}

.display-button:hover {
  background-color: #f5f5f5;
}

/* Grid icon */
.grid-icon {
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-template-rows: 1fr 1fr;
  gap: 2px;
  width: 16px;
  height: 16px;
}

.grid-square {
  background-color: #333;
  width: 100%;
  height: 100%;
}

/* List icon */
.list-icon {
  display: flex;
  flex-direction: column;
  gap: 3px;
  width: 16px;
  height: 16px;
}

.list-line {
  background-color: #333;
  height: 2px;
  width: 100%;
}

/* Grid view */
.grid-view {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(230px, 1fr));
  gap: 1rem;
}

.grid-item {
  transition: transform 0.2s;
}

.grid-item:hover {
  transform: translateY(-3px);
}

.item-card {
  border: 1px solid #eee;
  border-radius: 8px;
  overflow: hidden;
  height: 100%;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  background-color: white;
  display: flex;
  flex-direction: column;
}

.item-image-container {
  height: 160px;
  overflow: hidden;
}

.item-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.item-card:hover .item-image {
  transform: scale(1.05);
}

.item-info {
  padding: 1rem;
  display: flex;
  flex-direction: column;
  flex-grow: 1;
}

.item-title {
  margin: 0 0 0.5rem 0;
  font-size: 1.1rem;
}

.item-brief {
  margin: 0 0 0.75rem 0;
  font-size: 0.9rem;
  color: #555;
  flex-grow: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-details {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.item-price {
  margin: 0;
  font-weight: bold;
  color: #2c3e50;
}

.item-location {
  margin: 0;
  font-size: 0.85rem;
  color: #666;
}

/* List view */
.list-view {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.list-item {
  transition: transform 0.2s;
}

.list-item:hover {
  transform: translateX(3px);
}

.item-row {
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 0.75rem;
  background-color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.item-row-left {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.item-image-small {
  width: 80px;
  height: 80px;
  overflow: hidden;
  border-radius: 4px;
  flex-shrink: 0;
}

.item-image-small img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-info-list {
  display: flex;
  flex-direction: column;
}

.item-row-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 0.5rem;
}

/* Empty state */
.empty-state {
  text-align: center;
  padding: 3rem;
  background-color: #f9f9f9;
  border-radius: 8px;
  margin-top: 1rem;
}

/* Responsive adjustments */
@media screen and (max-width: 768px) {
  .grid-view {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  }

  .item-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.75rem;
    padding: 0.75rem;
  }

  .item-row-left {
    width: 100%;
  }

  .item-row-right {
    width: 100%;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
  }

  .item-image-container {
    height: 120px;
  }

  .item-image-small {
    width: 60px;
    height: 60px;
  }

  .item-title {
    font-size: 1rem;
  }

  .item-brief {
    font-size: 0.85rem;
    -webkit-line-clamp: 1;
  }
}
</style>
