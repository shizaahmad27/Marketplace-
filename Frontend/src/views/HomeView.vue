<script setup lang="ts">
/**
 * HomeView.vue
 * Serves as the home page view that displays all items
 * with support for toggling between all items and personalized recommendations.
 * It includes search, filtering, and display mode options.
 */
import DisplayToggle from '@/components/item/DisplayToggle.vue';
import Category from "@/components/home/CategoryList.vue";
import {onMounted, computed, ref, watch} from "vue";
import {useRouter} from "vue-router";
import {useI18n} from "vue-i18n";
import {useItemStore} from "@/stores/itemStore";
import ItemList from "@/components/item/ItemList.vue";
import MapButton from "@/components/map/MapButton.vue";
import { useImageStore } from '@/stores/imageStore.ts'
import SearchForm from "@/components/filtering/SearchForm.vue";
import { useFilterStore } from '@/stores/filterStore.ts'
import { Item } from '@/types/types.ts'
import { useSearchStore } from '@/stores/searchStore.ts'
import { useAuthStore } from '@/stores/auth.js'

const itemStore = useItemStore()
const { t } = useI18n();
const router = useRouter();
const imageStore = useImageStore()
const filterStore = useFilterStore()
const searchStore = useSearchStore()
const authStore = useAuthStore();

// UI state management
const displayMode = ref('card');
const recommendedItems = ref<Item[]>([]);
const viewMode = ref<'all' | 'recommended'>('all');
const currentUser = ref<number>(0);
const isLoading = ref(true);

// Updates between card and list display modes
const updateDisplay = (mode: string) => {
  displayMode.value = mode;
};

// Initialize component data
onMounted(async () => {
  // Reset filters and fetch items immediately
  filterStore.resetFilters();
  itemStore.fetchItems();

  // Start loading the user profile
  await authStore.fetchUserProfile();

  // Update currentUser once the profile is loaded
  if (authStore.user) {
    currentUser.value = authStore.user.id || 0;
    // Only attempt to load recommendations if we have a valid user ID
    if (currentUser.value) {
      await loadRecommendedItems();
    }
  }

  // Load images for items
  imageStore.getImagesForItems(itemStore.items);

  // Mark loading as complete
  isLoading.value = false;
});

// Watch for changes to the authStore.user
watch(() => authStore.user, (newUser) => {
  if (newUser && newUser.id && newUser.id !== currentUser.value) {
    currentUser.value = newUser.id;
    loadRecommendedItems();
  }
}, { deep: true });

// Navigation handler to view items on map
const goToMapPage = () => {
  router.push({ name: 'map' });
};

// Fetches personalized item recommendations based on user ID
const loadRecommendedItems = async () => {
  console.log("getting recommendations for user", authStore.user?.firstname || "Guest");
  if (currentUser.value) {
    recommendedItems.value = await searchStore.getRecommendedItems(currentUser.value);
  }
};

// Determines which items to display based on current view mode and filters
const displayItems = computed(() => {
  if (viewMode.value === 'all') {
    return filterStore.applyFilters(itemStore.items);
  } else {
    return recommendedItems.value;
  }
});

// Switches between all items and recommended items views
const switchView = (mode: 'all' | 'recommended') => {
  viewMode.value = mode;
};

</script>

<template>
  <div class="home-page">
    <!-- App Header -->
    <main class="main-container">

      <!-- Categories Section -->
      <div class="categories-section">
        <Category />
      </div>
      <!-- Search Section -->
      <div class="search-section">
        <div class="search-container">
          <SearchForm class="search-form"/>
        </div>
      </div>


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
            :disabled="!currentUser"
          >
            <span class="material-icons">recommend</span>
            {{ t('buttons.recommendedItems') }}
          </button>
        </div>
      </div>

      <!-- Items Section -->
      <div class="items-section">
        <div class="section-header">
          <h2>{{ viewMode === 'all' ? t('buttons.allItems') : t('buttons.recommendedItems') }}</h2>
          <div class="controls">
            <DisplayToggle @update:display="updateDisplay" />
            <MapButton @click="goToMapPage" />
          </div>
        </div>

        <div v-if="isLoading" class="loading-message">
          <span class="material-icons rotating">refresh</span>
          <p>{{ t('messages.loading') || 'Loading...' }}</p>
        </div>

        <div v-else-if="viewMode === 'recommended' && recommendedItems.length === 0" class="no-items-message">
          <span class="material-icons">stars</span>
          <p>{{ currentUser ? t('messages.noRecommendations') : t('messages.loginForRecommendations') || 'Please log in to see recommendations' }}</p>
        </div>

        <div v-else class="items-container">
          <ItemList
            :items="displayItems"
            :display="displayMode"
            :defaultItemsPerPage="12"
          />
        </div>
      </div>
    </main>
  </div>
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

.main-container {
  width: 100%;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 30px;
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
  padding: 0.75rem 1.5rem;
  background-color: transparent;
  border: none;
  cursor: pointer;
  font-weight: 500;
  font-size: 1.25rem;
  color: #666;
  transition: all 0.3s ease;
  position: relative;
}

.view-button:hover:not(.active):not(:disabled) {
  background-color: #f8f9fa;
  color: #333;
}

.view-button.active {
  background-color: #f0f7ff;
  color: #3498db;
  border-bottom: 3px solid #3498db;
}

.view-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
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

.section-header h2 {
  font-size: 20px;
  color: #2c3e50;
  font-weight: 600;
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

.no-items-message, .loading-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 20px;
  color: #999;
  background: #f9f9f9;
  border-radius: 8px;
  text-align: center;
  margin-bottom: 20px;
}

.no-items-message .material-icons, .loading-message .material-icons {
  font-size: 48px;
  margin-bottom: 16px;
  color: #bbb;
}

.loading-message .rotating {
  animation: rotate 1.5s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.no-items-message p, .loading-message p {
  font-size: 16px;
}

/* Responsive styles */
@media (max-width: 768px) {
  .app-header {
    border-radius: 0;
    margin: 0;
    width: 100%;
    padding: 15px;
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
  }

  .items-section {
    padding: 20px 15px;
  }
}
</style>
