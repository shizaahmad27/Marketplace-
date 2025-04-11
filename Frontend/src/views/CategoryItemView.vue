<script setup lang="ts">
/**
 * CategoryItemView.vue
 * Displays items within a specific category, identified by the URL slug.
 * Manages loading states, category data retrieval, and item filtering functionality.
 */
import {computed, onMounted, ref, watch} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import {useCategoryStore} from '@/stores/categoryStore';
import {useItemStore} from '@/stores/itemStore';
import {useImageStore} from "@/stores/imageStore";
import ItemList from '@/components/item/ItemList.vue';
import FilterTable from '@/components/filtering/FilterTable.vue';
import {useFilterStore} from '@/stores/filterStore';
import MapButton from '@/components/map/MapButton.vue';
import SearchForm from '@/components/filtering/SearchForm.vue';
import DisplayToggle from '@/components/item/DisplayToggle.vue';
import Category from '@/components/home/CategoryList.vue';

const route = useRoute();
const router = useRouter();
const categoryStore = useCategoryStore();
const itemStore = useItemStore();
const imageStore = useImageStore();
const filterStore = useFilterStore();
const displayMode = ref('card');

// Get category slug from route params
const categorySlug = ref(route.params.slug as string);
const loading = ref(true);
const error = ref<string | null>(null);

// Updates item display mode (card or list view)
const updateDisplay = (mode: string) => {
  displayMode.value = mode;
};

// Loads category data and handles errors
const fetchData = async () => {
  loading.value = true;
  error.value = null;

  try {
    if (categorySlug.value && !categoryStore.getCategoryBySlug(categorySlug.value)) {
      error.value = "Category not found.";
    }
  } catch (err: any) {
    error.value = "Failed to load content. Please try again later.";
    console.error("Error loading category data:", err);
  } finally {
    loading.value = false;
  }
}

// Load data when component mounts
onMounted(() => fetchData());

// Reload data when category slug changes in URL
watch(() => route.params.slug, (newSlug) => {
  if (newSlug !== categorySlug.value) {
    categorySlug.value = newSlug as string;
    fetchData();
  }
});

// Gets the current category based on the slug
const category = computed(() => categoryStore.getCategoryBySlug(categorySlug.value));

// Filters items to show only those belonging to the current category
// and applies any additional filters from the filter store
const displayItems = computed(() => {
  const currentCategory = category.value;
  if (currentCategory === undefined || currentCategory === null) {
    return [];
  }

  const categoryItems = itemStore.items.filter(item =>
    item.category.id === currentCategory.id
  );

  return filterStore.applyFilters(categoryItems)
});

// Helper function for displaying item counts
const getItemCountText = computed(() => {
  const count = displayItems.value.length;
  return count === 1 ? '1 item' : `${count} items`;
});

// Navigation function to return to main categories page
const goBackToAllCategories = () => {
  router.push({ name: 'home' });
};

// Navigation function to view items on map
const goToMapPage = () => {
  router.push({ name: 'map' });
};

</script>

<template>
  <div class="category-view">

    <main class="main-container">
      <!-- Categories Section -->
      <div class="categories-section">
        <Category />
      </div>

      <!-- Search Section -->
      <div class="search-section">
        <div class="section-header">
          <h2>Search</h2>
        </div>
        <div class="search-container">
          <SearchForm class="search-form"/>
        </div>
      </div>

      <!-- Loading state -->
      <div v-if="loading" class="loading-section">
        <div class="loading-spinner"></div>
        <p>Loading category...</p>
      </div>

      <!-- Error state -->
      <div v-else-if="error" class="error-section">
        <div class="error-icon">
          <span class="material-icons">error_outline</span>
        </div>
        <p class="error-message">{{ error }}</p>
        <button @click="fetchData" class="retry-button">Try Again</button>
      </div>

      <!-- Content when loaded successfully -->
      <div v-else-if="category">
        <div class="category-info-section">
          <div class="category-banner">
            <div class="category-icon">
              <span class="material-icons">{{ category.iconName || 'category' }}</span>
            </div>
            <div class="category-header-content">
              <h2 class="category-name">{{ category.name }}</h2>
              <div class="category-meta">
                <span class="item-count">{{ getItemCountText }}</span>
              </div>
            </div>
          </div>
          <div class="category-description">
            {{ category.description }}
          </div>
        </div>

        <!-- Two-column layout with filter and items -->
        <div class="content-layout">
          <!-- Left sidebar with filters -->
          <div class="filter-sidebar">
            <div class="filter-container">
              <div class="section-header">
                <h2>Filters</h2>
              </div>
              <FilterTable />
            </div>
          </div>

          <!-- Right content area with items -->
          <div class="items-area">
            <div class="items-section">
              <div class="section-header">
                <div class="header-left">
                  <h2>Items</h2>
                  <span class="category-label">{{ category.name }}</span>
                </div>
                <div class="controls">
                  <DisplayToggle @update:display="updateDisplay" />
                  <MapButton @click="goToMapPage" />
                </div>
              </div>

              <div v-if="displayItems.length > 0" class="items-container">
                <ItemList
                  :items="displayItems"
                  :display="displayMode"
                  :defaultItemsPerPage="10"
                />
              </div>
              <div v-else class="no-items-message">
                <span class="material-icons">search_off</span>
                <p>No items found in this category matching your criteria.</p>
                <p>Try adjusting your filters or check back later!</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Not found state -->
      <div v-else-if="!loading && !error" class="not-found-section">
        <span class="material-icons">folder_off</span>
        <h2 class="not-found-title">Category not found</h2>
        <p class="not-found-message">The category you're looking for doesn't exist or has been removed.</p>
        <button @click="goBackToAllCategories" class="back-button">Back to Categories</button>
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

.category-view {
  font-family: 'Roboto', Arial, sans-serif;
  background: #f5f7fa;
  color: #333;
  min-height: 100vh;
}

.app-header {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px 30px;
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

.category-title {
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 0.5px;
  text-align: center;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.main-container {
  width: 100%;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 2px solid #eaeaea;
  margin-bottom: 16px;
}

.section-header h2 {
  font-size: 20px;
  color: #2c3e50;
  font-weight: 600;
  margin: 0;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.category-label {
  font-size: 14px;
  color: #3498db;
  font-weight: 500;
}

/* Categories Section */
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

/* Search Section */
.search-section {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  padding: 20px;
  overflow: hidden;
}

.search-section:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.search-container {
  width: 100%;
}

.search-form {
  width: 100%;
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
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* Error Section */
.error-section {
  background: white;
  border-radius: 12px;
  padding: 40px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  text-align: center;
}

.error-icon {
  color: #e74c3c;
  font-size: 48px;
  margin-bottom: 16px;
}

.error-message {
  font-size: 18px;
  margin-bottom: 24px;
  color: #666;
}

.retry-button {
  padding: 10px 20px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.retry-button:hover {
  background: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* Category Info Section */
.category-info-section {
  background: white;
  border-radius: 12px;
  padding: 0;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  overflow: hidden;
}

.category-info-section:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.category-banner {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px;
  background: linear-gradient(to right, rgba(52, 152, 219, 0.1), rgba(52, 152, 219, 0.05));
  border-bottom: 1px solid #eaeaea;
}

.category-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background-color: #3498db;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 10px rgba(52, 152, 219, 0.2);
}

.category-icon .material-icons {
  font-size: 32px;
  color: white;
}

.category-header-content {
  flex: 1;
}

.category-name {
  font-size: 24px;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 5px;
}

.category-meta {
  display: flex;
  align-items: center;
  gap: 15px;
}

.item-count {
  font-size: 15px;
  color: #7f8c8d;
  font-weight: 500;
}

.category-description {
  font-size: 16px;
  line-height: 1.6;
  color: #555;
  padding: 24px;
}

/* Content Layout */
.content-layout {
  display: flex;
  gap: 30px;
  margin-top: 20px;
}

.filter-sidebar {
  flex: 0 0 280px;
}

.items-area {
  flex: 1;
}

.filter-container {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.filter-container:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.items-section {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.items-section:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.controls {
  display: flex;
  gap: 15px;
  align-items: center;
}

.items-container {
  width: 100%;
}

/* No Items Message */
.no-items-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 20px;
  color: #7f8c8d;
  background: #f9f9f9;
  border-radius: 8px;
  text-align: center;
}

.no-items-message .material-icons {
  font-size: 48px;
  margin-bottom: 16px;
  color: #bbb;
}

.no-items-message p {
  font-size: 16px;
  margin-bottom: 8px;
}

/* Not Found Section */
.not-found-section {
  background: white;
  border-radius: 12px;
  padding: 40px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  text-align: center;
}

.not-found-section .material-icons {
  font-size: 64px;
  color: #95a5a6;
  margin-bottom: 24px;
}

.not-found-title {
  font-size: 24px;
  color: #2c3e50;
  margin-bottom: 16px;
}

.not-found-message {
  font-size: 16px;
  color: #7f8c8d;
  margin-bottom: 24px;
  max-width: 500px;
}

.back-button {
  padding: 10px 20px;
  background: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.back-button:hover {
  background: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* Responsive styles */
@media screen and (max-width: 992px) {
  .content-layout {
    flex-direction: column;
  }

  .filter-sidebar {
    flex: none;
    width: 100%;
  }
}

@media screen and (max-width: 768px) {
  .app-header {
    border-radius: 0;
    margin: 0;
    width: 100%;
    padding: 15px;
  }

  .category-title {
    font-size: 24px;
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

  .category-banner {
    padding: 16px;
    flex-direction: column;
    text-align: center;
  }

  .category-icon {
    margin-bottom: 10px;
  }

  .category-name {
    font-size: 22px;
  }

  .items-section,
  .filter-container,
  .search-section,
  .category-info-section .category-description {
    padding: 15px;
  }

  .loading-section,
  .error-section,
  .not-found-section {
    padding: 30px 15px;
  }
}
</style>
