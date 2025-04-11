<script setup lang="ts">
/**
 * HomeView.vue
 * Serves as the home page view that displays all items
 * with support for toggling between all items and personalized recommendations.
 * It includes search, filtering, and display mode options.
 */
import DisplayToggle from '@/components/item/DisplayToggle.vue'
import Category from '@/components/home/CategoryList.vue'
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { useItemStore } from '@/stores/itemStore'
import ItemList from '@/components/item/ItemList.vue'
import MapButton from '@/components/map/MapButton.vue'
import { useImageStore } from '@/stores/imageStore.ts'
import SearchForm from '@/components/filtering/SearchForm.vue'
import { useFilterStore } from '@/stores/filterStore.ts'
import { Item } from '@/types/types.ts'
import { useSearchStore } from '@/stores/searchStore.ts'
import { useAuthStore } from '@/stores/auth.js'

const itemStore = useItemStore()
const { t } = useI18n()
const router = useRouter()
const imageStore = useImageStore()
const filterStore = useFilterStore()
const searchStore = useSearchStore()
const authStore = useAuthStore()
const currentUser = ref(0)

// UI state management
const displayMode = ref('card')
const recommendedItems = ref<Item[]>([])
const viewMode = ref<'all' | 'recommended'>('all')
const isLoading = ref(true)

// Updates between card and list display modes
const updateDisplay = (mode: string) => {
  displayMode.value = mode
}

// Initialize component data
onMounted(async () => {
  // Reset filters and fetch items immediately
  filterStore.resetFilters()
  itemStore.fetchItems()

  // Start loading the user profile
  await authStore.fetchUserProfile()

  // Update currentUser once the profile is loaded
  if (authStore.user) {
    currentUser.value = authStore.user.id || 0
    // Only attempt to load recommendations if we have a valid user ID
    if (currentUser.value) {
      await loadRecommendedItems()
    }
  }

  // Load images for items
  await imageStore.getImagesForItems(itemStore.items)

  // Mark loading as complete
  isLoading.value = false
})

// Watch for changes to the authStore.user
watch(
  () => authStore.user,
  (newUser) => {
    if (newUser && newUser.id && newUser.id !== currentUser.value) {
      currentUser.value = newUser.id
      loadRecommendedItems()
    }
  },
  { deep: true },
)

// Navigation handler to view items on map
const goToMapPage = () => {
  router.push({ name: 'map' })
}

// Fetches personalized item recommendations based on user ID
const loadRecommendedItems = async () => {
  console.log('getting recommendations for user', authStore.user?.firstname || 'Guest')
  if (currentUser.value) {
    recommendedItems.value = await searchStore.getRecommendedItems(currentUser.value)
  }
}

// Determines which items to display based on current view mode and filters
const displayItems = computed(() => {
  if (viewMode.value === 'all') {
    return filterStore.applyFilters(itemStore.items)
  } else {
    return recommendedItems.value
  }
})

// Switches between all items and recommended items views
const switchView = (mode: 'all' | 'recommended') => {
  viewMode.value = mode
}

// Helper function for displaying item counts
const getItemCountText = computed(() => {
  const count = displayItems.value.length
  return count === 1 ? '1 item' : `${count} items`
})
</script>

<template>
  <main class="main-container">
    <!-- Categories Section -->
    <div class="categories-section">
      <Category />
    </div>

    <!-- Search Section -->
    <div class="search-section">
      <div class="search-container">
        <SearchForm class="search-form" />
      </div>
    </div>

    <!-- Main Content Area -->
    <div class="content-area">
      <!-- View Toggle Section -->
      <div class="view-toggle-section">
        <div class="view-toggle-container">
          <button
            class="view-button"
            :class="{ active: viewMode === 'all' }"
            @click="switchView('all')"
          >
            <span class="material-icons">view_list</span>
            {{ t('buttons.allItems') }}
          </button>
          <button
            class="view-button"
            :class="{ active: viewMode === 'recommended' }"
            @click="switchView('recommended')"
          >
            <span class="material-icons">recommend</span>
            {{ t('buttons.recommendedItems') }}
          </button>
        </div>
      </div>

      <!-- Loading State -->
      <div v-if="isLoading" class="loading-section">
        <div class="loading-spinner"></div>
        <p>Loading items...</p>
      </div>

      <!-- Items Section -->
      <div v-else class="items-section">
        <div class="section-header">
          <div class="header-left">
            <h2>
              {{ viewMode === 'all' ? t('buttons.allItems') : t('buttons.recommendedItems') }}
            </h2>
            <span class="item-count">{{ getItemCountText }}</span>
          </div>
          <div class="controls">
            <DisplayToggle @update:display="updateDisplay" />
            <MapButton @click="goToMapPage" />
          </div>
        </div>

        <div
          v-if="viewMode === 'recommended' && recommendedItems.length === 0"
          class="no-items-message"
        >
          <span class="material-icons">stars</span>
          <p>{{ t('messages.noRecommendations') }}</p>
          <button class="view-all-button" @click="switchView('all')">View All Items</button>
        </div>

        <div v-else-if="displayItems.length === 0" class="no-items-message">
          <span class="material-icons">search_off</span>
          <p>No items found matching your criteria.</p>
          <p>Try adjusting your search or check back later!</p>
        </div>

        <div v-else class="items-container">
          <ItemList :items="displayItems" :display="displayMode" :defaultItemsPerPage="12" />
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/icon?family=Material+Icons');

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.home-page {
  font-family: 'Roboto', Arial, sans-serif;
  background: #f5f7fa;
  color: #333;
  min-height: 100vh;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  background: linear-gradient(to right, #2c3e50, #4a6572);
  color: white;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  border-radius: 15px;
  margin: 20px;
  width: calc(100% - 40px);
  z-index: 1000;
}

.app-name {
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.main-container {
  width: 100%;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.content-area {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.categories-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  overflow: hidden;
}

.categories-section:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.search-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  overflow: hidden;
}

.search-section:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.search-container {
  width: 100%;
  padding: 20px 25px;
}

.search-form {
  width: 100%;
}

.view-toggle-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  padding: 0;
  transition: all 0.3s ease;
  overflow: hidden;
}

.view-toggle-section:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.view-toggle-container {
  display: flex;
  width: 100%;
}

.view-button {
  flex: 1;
  padding: 16px;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 16px;
  font-weight: 500;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  gap: 8px;
  position: relative;
}

.view-button .material-icons {
  font-size: 20px;
}

.view-button:hover:not(.active) {
  background-color: #f8f9fa;
  color: #333;
}

.view-button.active {
  color: #3498db;
  font-weight: 600;
}

.view-button.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background-color: #3498db;
}

/* Loading Section */
.loading-section {
  background: white;
  border-radius: 12px;
  padding: 40px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.loading-spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-radius: 50%;
  border-top: 4px solid #3498db;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.items-section {
  background: white;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.items-section:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #eaeaea;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.section-header h2 {
  font-size: 20px;
  color: #2c3e50;
  font-weight: 600;
}

.item-count {
  font-size: 14px;
  color: #7f8c8d;
}

.controls {
  display: flex;
  gap: 15px;
  align-items: center;
}

.items-container {
  width: 100%;
  position: relative;
}

.no-items-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 60px 20px;
  color: #7f8c8d;
  background: #f8f9fa;
  border-radius: 8px;
  text-align: center;
  margin-bottom: 20px;
}

.no-items-message .material-icons {
  font-size: 64px;
  margin-bottom: 24px;
  color: #bbb;
}

.no-items-message p {
  font-size: 17px;
  margin-bottom: 8px;
}

.view-all-button {
  margin-top: 20px;
  padding: 10px 20px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.view-all-button:hover {
  background: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* Responsive styles */
@media (max-width: 768px) {
  .app-header {
    border-radius: 0;
    margin: 0;
    width: 100%;
    padding: 15px;
  }
}

.main-container {
  padding: 15px;
  gap: 20px;
}

.section-header {
  flex-direction: column;
  align-items: flex-start;
  gap: 15px;
}

.controls {
  align-self: flex-end;
  width: 100%;
  justify-content: flex-end;
}

.view-button {
  padding: 12px;
}

.items-section {
  padding: 20px 15px;
}
</style>
