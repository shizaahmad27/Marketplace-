<script setup lang="ts">
import DisplayToggle from '@/components/item/DisplayToggle.vue';
import Category from "@/components/home/CategoryList.vue";
import {onMounted, computed, ref} from "vue";
import {useRouter} from "vue-router";
import {useI18n} from "vue-i18n";
import {useItemStore} from "@/stores/itemStore";
import ItemList from "@/components/item/ItemList.vue";
import MapButton from "@/components/map/MapButton.vue";
import { useImageStore } from '@/stores/imageStore.ts'
import { useCategoryStore } from '@/stores/categoryStore.ts'
import SearchForm from "@/components/filtering/SearchForm.vue";
import { useFilterStore } from '@/stores/filterStore.ts'
import { useUserStore } from '@/stores/userStore.ts'
import { Item } from '@/types/types.ts'
import { useSearchStore } from '@/stores/searchStore.ts'
import { useAuthStore } from '@/stores/auth.js'

const itemStore = useItemStore()
const { t } = useI18n();
const router = useRouter();
const imageStore = useImageStore()
const filterStore = useFilterStore()
const userStore = useUserStore();
const searchStore = useSearchStore()
const displayMode = ref('card');
const authsStore = useAuthStore();

const recommendedItems = ref<Item[]>([]);
const viewMode = ref<'all' | 'recommended'>('all');

const updateDisplay = (mode: string) => {
  displayMode.value = mode;
};

onMounted(() => {
  filterStore.resetFilters();

  if(itemStore.items.length === 0){
    itemStore.fetchItems(1, 10);
    imageStore.getImagesForItems(itemStore.items);
  }
  loadRecommendedItems();
});

const goToMapPage = () => {
  router.push({ name: 'map' });
};

const loadRecommendedItems = async () => {
  console.log("getting recommendations for user", authsStore.user?.firstname)
  if(authsStore.user?.id) {
    recommendedItems.value = await searchStore.getRecommendedItems(authsStore.user.id || 0);
  }
};

const displayItems = computed(() => {
  if (viewMode.value === 'all') {
    return filterStore.hasActiveSearch ? filterStore.applyFilters(itemStore.items) : itemStore.items;
  } else {
    return filterStore.applyFilters(recommendedItems.value);
  }
});

const switchView = (mode: 'all' | 'recommended') => {
  viewMode.value = mode;
};

</script>

<template>
  <div>
    <Category />
    <SearchForm class="flex-grow"/>
    <div class="layout-table">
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
  width: 100%;
}

.flex-grow {
  flex-grow: 1;
  flex-basis: 0;
  min-width: 0;
}

.layout-table {
  width: 100%;
  border-collapse: collapse;
}

.item-cell {
  width: 100%;
}

.view-toggle-container {
  display: flex;
  justify-content: center;
  margin: 5rem auto 0 0;
  max-width: 100%;
  position: relative;
  border-bottom: 3px solid #333;
}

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
  font-size: 1.25rem;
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

.view-button.active::after {
  content: '';
  position: absolute;
  bottom: -3px;
  left: 0;
  width: 100%;
  height: 3px;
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
    max-width: 550px;
    margin: 1rem auto;
  }

  .view-button {
    padding: 0.6rem 1rem;
    font-size: 1.1rem;
  }
}
</style>
