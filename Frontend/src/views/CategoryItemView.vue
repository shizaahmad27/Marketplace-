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
    <Category />
    <div class="header-container">
      <SearchForm />
    </div>

    <!-- Loading state -->
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p>Loading category...</p>
    </div>

    <!-- Content when loaded successfully -->
    <div v-else>
      <div class="category-header">
        <h1 v-if="category">{{ category.name }}</h1>
        <h1 v-else class="not-found">Category not found</h1>
        <p v-if="category" class="category-description">{{ category.description }}</p>
      </div>

      <!-- Two-column layout with filter and items -->
      <div v-if="category" class="content-layout">
        <!-- Left sidebar with filters -->
        <div class="filter-sidebar">
          <FilterTable />
        </div>

        <!-- Right content area with items -->
        <div class="items-area">
          <div v-if="displayItems.length > 0">
            <div class="item-views">
              <DisplayToggle @update:display="updateDisplay" />
              <MapButton @click="goToMapPage" />
            </div>
            <ItemList
              :items="displayItems"
              :display="displayMode"
              :defaultItemsPerPage="10"
            />
          </div>
          <div v-else class="no-items">
            <p>No items found matching your criteria.</p>
            <p>Try adjusting your filters or check back later!</p>
          </div>
        </div>
      </div>

      <!-- Back button when category not found -->
      <div v-if="!category && !loading && !error" class="not-found-actions">
        <button @click="goBackToAllCategories" class="back-button">Back to Categories</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.header-container {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.category-view {
  width: 100%;
  margin: 0 auto;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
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

.error-container {
  text-align: center;
  padding: 2rem;
  background-color: #fff0f0;
  border-radius: 8px;
  margin: 2rem 0;
}

.category-header {
  margin-bottom: 2rem;
  border-bottom: 1px solid #eee;
  padding-bottom: 1rem;
  padding-top: 10px;
}

.item-views {
  display: flex;
  margin-bottom: 1rem;
}

.category-description {
  font-size: 1.1rem;
  color: #555;
  line-height: 1.6;
  margin-top: 1rem;
}

/* Two-column layout styles */
.content-layout {
  display: flex;
  gap: 2rem;
  margin-top: 1.5rem;
}

.filter-sidebar {
  flex: 0 0 280px;
}

.items-area {
  flex: 1;
}

.no-items {
  text-align: center;
  padding: 3rem;
  background-color: #f9f9f9;
  border-radius: 8px;
  color: #666;
}

.not-found {
  color: #e74c3c;
}

.not-found-actions {
  margin-top: 2rem;
  text-align: center;
}

.retry-button, .back-button {
  padding: 0.75rem 1.5rem;
  border-radius: 4px;
  border: none;
  font-weight: bold;
  cursor: pointer;
  margin: 0 0.5rem;
}

.retry-button {
  background-color: #5cb85c;
  color: white;
}

.back-button {
  background-color: #f0ad4e;
  color: white;
}

/* Responsive styles */
@media screen and (max-width: 768px) {
  .category-view {
    padding: 1rem;
  }

  .category-header h1 {
    font-size: 1.8rem;
  }

  .content-layout {
    flex-direction: column;
    gap: 1rem;
  }

  .filter-sidebar {
    flex: none;
    width: 100%;
    margin-bottom: 1rem;
  }

  .items-header {
    font-size: 1.3rem;
  }

  .category-description {
    font-size: 1rem;
  }

  .retry-button, .back-button {
    padding: 0.6rem 1.2rem;
    font-size: 0.9rem;
  }

  .no-items {
    padding: 2rem 1rem;
  }
}
</style>
