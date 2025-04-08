<script setup lang="ts">
import DisplayToggle from '@/components/DisplayToggle.vue';
import Category from "@/components/Category.vue";
import {onMounted, computed, ref} from "vue";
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
const displayMode = ref('card');

const recommendedItems = ref<Item[]>([]);
const viewMode = ref<'all' | 'recommended'>('all');

const updateDisplay = (mode: string) => {
  displayMode.value = mode;
};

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
    </div>
    <div class="layout-table">
      <Category />
      <div class="view-toggle-container">
        <button
          class="view-button"
          :class="{ active: viewMode === 'all' }"
          @click="switchView('all')"
        >
          {{ t('buttons.allItems') }}
        </button>
        <button
          class="view-button"
          :class="{ active: viewMode === 'recommended' }"
          @click="switchView('recommended')"
        >
          {{ t('buttons.recommendedItems') }}
        </button>
      </div>
      <div class="item-cell">
        <div class = "item-views">
        <DisplayToggle @update:display="updateDisplay" />
        <MapButton @click="goToMapPage" />
        </div>
        <div v-if="viewMode === 'recommended' && recommendedItems.length === 0" class="no-recommendations">
          {{ t('messages.noRecommendations') }}
        </div>
        <ItemList
          :items="displayItems"
          :display="displayMode"
          :defaultItemsPerPage="12"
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
  margin-bottom: 1.5rem;
  margin-top: 7%;
}

.layout-table {
  width: 100%;
  border-collapse: collapse;
}

.item-cell {
  width: 100%;
}

/* View toggle with longer black underline and larger text */
.view-toggle-container {
  display: flex;
  justify-content: center;
  margin: 5rem auto 0 0;
  max-width: 100%; /* Increased from 500px to make line longer */
  position: relative;
  border-bottom: 3px solid #333; /* Made line slightly thicker */
}

/* Vertical separator between buttons */
.view-toggle-container::after {
  content: '';
  position: absolute;
  top: 20%;
  left: 50%;
  height: 60%;
  width: 1px;
  background-color: #333;
}

.view-button {
  flex: 1;
  padding: 0.75rem 1.5rem;
  background-color: transparent;
  border: none;
  cursor: pointer;
  font-weight: 500;
  font-size: 1.25rem; /* Increased from 1rem for bigger text */
  color: #666;
  transition: all 0.3s ease;
  position: relative;
}

.view-button:hover:not(.active) {
  color: #333;
}

.view-button.active {
  color: #000;
  font-weight: 600;
}

/* Indicator line for active tab */
.view-button.active::after {
  content: '';
  position: absolute;
  bottom: -3px; /* Adjusted to match thicker bottom border */
  left: 0;
  width: 100%;
  height: 3px; /* Made indicator line thicker too */
  background-color: #000;
  z-index: 1;
}

.no-recommendations {
  text-align: center;
  padding: 2.5rem;
  background-color: #f8f9fa;
  border-radius: 8px;
  color: #566573;
  font-style: italic;
  margin: 1rem 0;
  border: 1px dashed #e0e0e0;
}

h1 {
  color: #2c3e50;
  font-size: 1.75rem;
  margin-bottom: 1.5rem;
  font-weight: 600;
  text-align: center;
}
.item-views{
  display: flex;
}

@media screen and (max-width: 768px) {
  .layout-table,
  .layout-table tr,
  .layout-table td {
    display: block;
    width: 100%;
  }

  .view-toggle-container {
    width: 95%;
    max-width: 550px; /* Increased from 350px for mobile */
    margin: 1rem auto;
  }

  .view-button {
    padding: 0.6rem 1rem;
    font-size: 1.1rem; /* Increased from 0.9rem for mobile */
  }

}
</style>
