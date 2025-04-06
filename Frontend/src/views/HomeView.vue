<script setup lang="ts">
import Category from "@/components/Category.vue";
import {onMounted, computed, ref, watch} from "vue";
import {useRouter} from "vue-router";
import {useI18n} from "vue-i18n";
import {useItemStore} from "@/stores/itemStore";
import ItemList from "@/components/ItemList.vue";
import MapButton from "@/components/map/MapButton.vue";
import { useImageStore } from '@/stores/imageStore.ts'
import { useCategoryStore } from '@/stores/categoryStore.ts'
import SearchForm from "@/components/filtering/SearchForm.vue";
import { useFilterStore } from '@/stores/filterStore.ts'
import { useUserStore } from '@/stores/userStore.ts'
import { Item } from '@/types/types.ts'
import { useSearchStore } from '@/stores/searchStore.ts'

const itemStore = useItemStore()
const { t } = useI18n();
const router = useRouter();
const imageStore = useImageStore()
const categoryStore = useCategoryStore()
const filterStore = useFilterStore()
const userStore = useUserStore();
const searchStore = useSearchStore()

const recommendedItems = ref<Item[]>([]);
const viewMode = ref<'all' | 'recommended'>('all');


onMounted(() => {
  Promise.all([
    userStore.fetchUserData(),
    itemStore.fetchItems(),
    imageStore.fetchImages(),
    categoryStore.fetchCategories()
  ]).then(() => {loadRecommendedItems()})
});

const goToMapPage = () => {
  router.push({ name: 'map' });
};

const loadRecommendedItems = async () => {
  console.log("getting recommendations for user", userStore.user?.firstname)
  if(userStore.$id) {
    recommendedItems.value = await searchStore.getRecommendedItems(userStore?.user?.id || 0);
  }
};

const displayItems = computed(() => {
  return viewMode.value === 'all' ? filterStore.filteredItems : filterStore.applyFilters(recommendedItems.value);
});

const switchView = (mode: 'all' | 'recommended') => {
  viewMode.value = mode;
};

</script>

<template>
  <div>
    <div class="header-container">
      <SearchForm />
      <MapButton @click="goToMapPage" />
    </div>
    <div class="layout-table">
      <Category />
      <div class="view-toggle-container">
        <button
          class="view-button"
          :class="{ active: viewMode === 'all' }"
          @click="switchView('all')"
        >
          {{ t('All Items') }}
        </button>
        <button
          class="view-button"
          :class="{ active: viewMode === 'recommended' }"
          @click="switchView('recommended')"
        >
          {{ t('Recommended Items') }}
        </button>
      </div>
      <div class="item-cell">
        <h1>{{ viewMode === 'all' ? t('All Posts') : t('Recommended Posts') }}</h1>
        <div v-if="viewMode === 'recommended' && recommendedItems.length === 0" class="no-recommendations">
          {{ t('No recommendations available. Try searching for more items!') }}
        </div>
        <ItemList
          :items="displayItems"
          :defaultItemsPerPage="10"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.header-container {
  display: flex;
  align-items: center;
  gap: 1rem;
  justify-content: center;
}

.layout-table {
  width: 100%;
  border-collapse: collapse;
}

.item-cell {
  vertical-align: top;
  padding: 1rem;
  width: 100%;
}

.view-toggle-container {
  display: flex;
  justify-content: center;
  margin: 1rem 0;
  gap: 0.5rem;
}

.view-button {
  padding: 0.5rem 1rem;
  background-color: #f0f0f0;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s ease;
}

.view-button:hover {
  background-color: #e0e0e0;
}

.view-button.active {
  background-color: #4caf50;
  color: white;
  border-color: #4caf50;
}

.no-recommendations {
  text-align: center;
  padding: 2rem;
  color: #666;
  font-style: italic;
}

@media screen and (max-width: 768px) {
  .layout-table,
  .layout-table tr,
  .layout-table td {
    display: block;
    width: 100%;
  }

  .view-toggle-container {
    flex-direction: row;
    margin: 0.5rem 0;
  }
}
</style>
