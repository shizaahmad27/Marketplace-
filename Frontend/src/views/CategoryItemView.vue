<script setup lang="ts">
import {computed, onMounted, ref, watch} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import {useCategoryStore} from '@/stores/categoryStore';
import {useItemStore} from '@/stores/itemStore';
import {useImageStore} from "@/stores/imageStore";
import ItemList from '@/components/ItemList.vue';
import FilterTable from '@/components/filtering/FilterTable.vue';
import { useFilterStore } from '@/stores/filterStore';
import ItemsDisplay from '@/components/item/ItemsDisplay.vue';
import MapButton from '@/components/map/MapButton.vue';
import SearchForm from '@/components/filtering/SearchForm.vue';

const route = useRoute();
const router = useRouter();
const categoryStore = useCategoryStore();
const itemStore = useItemStore();
const imageStore = useImageStore();
const filterStore = useFilterStore();

const categorySlug = ref(route.params.slug as string);
const loading = ref(true);
const error = ref<string | null>(null);

const fetchData = async () => {
  loading.value = true;
  error.value = null;

  try {
    await Promise.all([
      categoryStore.fetchCategories(),
      itemStore.fetchItems(),
      imageStore.fetchImages()
    ]);

    if (categorySlug.value && !categoryStore.getCategoryBySlug(categorySlug.value)) {
      error.value = "Category not found.";
    }
  } catch (error) {
    error.value = "Failed to load content. Please try again later.";
    console.error("Error loading category data:", error);
  } finally {
    loading.value = false;
  }
}

onMounted(() => fetchData());

watch(() => route.params.slug, (newSlug) => {
  if (newSlug !== categorySlug.value) {
    categorySlug.value = newSlug as string;
    fetchData();
  }
});

const category = computed(() => {
  return categoryStore.getCategoryBySlug(categorySlug.value);
});

const displayItems = computed(() => {
  if (!category.value) return [];

  const categoryItems = itemStore.items
    .filter(item => {
      const categoryId = item.categoryId || (item.category && item.category.id);
      return categoryId === category.value.id;
    });

  return filterStore.applyFilters(categoryItems)
    .map(item => ({
      id: item.id,
      title: item.name,
      price: item.price
    }));
});

const goBackToAllCategories = () => {
  router.push({ name: 'home' });
};

const goToMapPage = () => {
  router.push({ name: 'map' });
};

</script>

<template>
  <div class="category-view">
    <!-- Loading state -->
    <div v-if="loading" class="loading-container">
      <div class="loading-spinner"></div>
      <p>Loading category...</p>
    </div>

    <!-- Error state -->
    <div v-else-if="error" class="error-container">
      <h2>{{ error }}</h2>
      <button @click="fetchData" class="retry-button">Try Again</button>
      <button @click="goBackToAllCategories" class="back-button">Back to Categories</button>
    </div>

    <!-- Content when loaded successfully -->
    <div v-else>
      <div class="category-header">
        <h1 v-if="category">{{ category.name }}</h1>
        <h1 v-else class="not-found">Category not found</h1>
        <p v-if="category" class="category-description">{{ category.description }}</p>
        <div class="header-container">
          <SearchForm />
          <MapButton @click="goToMapPage" />
        </div>
      </div>

      <!-- Two-column layout with filter and items -->
      <div v-if="category" class="content-layout">
        <!-- Left sidebar with filters -->
        <div class="filter-sidebar">
          <FilterTable />
        </div>

        <!-- Right content area with items -->
        <div class="items-area">
          <h2 class="items-header">Items in this category</h2>

          <div v-if="displayItems.length > 0">
            <ItemList
              :items="displayItems"
              :defaultItemsPerPage="10"
            />
            <ItemsDisplay
              :items="itemStore.getFullItemsByIds(displayItems.map(item => item.id))"
              :images="imageStore.getItemImagesMap()"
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

.items-header {
  margin-bottom: 1.5rem;
  font-size: 1.5rem;
}

.no-items {
  text-align: center;
  padding: 3rem;
  background-color: #f9f9f9;
  border-radius: 8px;
  color: #666;
}

.not-found {
  color: #d9534f;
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
