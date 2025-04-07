<script setup lang="ts">
import FilterRadios from '@/components/filtering/FilterRadios.vue'
import FilterAddress from '@/components/filtering/FilterAddress.vue'
import PriceFilter from '@/components/filtering/FilterPrice.vue'
import SortingFilter from '@/components/filtering/SortingFilter.vue'
import MapComponent from '@/components/map/MapComponent.vue'

import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useItemStore } from '@/stores/itemStore'
import { useFilterStore } from '@/stores/filterStore'
import { useImageStore } from '@/stores/imageStore'

const route = useRoute()
const itemStore = useItemStore()
const filterStore = useFilterStore()
const imageStore = useImageStore()

const isMapPage = computed(() => {
  return route.name === 'map' || route.path.includes('/map')
})

onMounted(async () => {
  try {
    /*await itemStore.fetchItems();*/
   /* await imageStore.fetchImages();*/
    // await itemStore.fetchItems();
    // await imageStore.fetchImages();
  } catch (error) {
    console.error("Error in onMounted:", error);
  }
});

const handleRadioFilter = (filter: string) => {
  filterStore.radioFilter = filter
}

const handleAddressFilter = (filter: { address: string; range: number }) => {
  filterStore.filterAddress = filter
}

const handlePriceFilter = (filter: { minPrice: number | null; maxPrice: number | null }) => {
  filterStore.minPriceFilter = filter.minPrice
  filterStore.maxPriceFilter = filter.maxPrice
}

const handleSort = (sortValue: string) => {
  filterStore.sortOrder = sortValue
}

const displayItems = computed(() => {
  const filteredItems = computed(() => filterStore.filteredItems)

  return filteredItems.value.map(item => ({
      id: item.id,
      title: item.name,
      price: item.price
    }));
});
</script>

<template>
  <div class="filter-container">
    <h3 class="filter-heading">Filter Options</h3>
    <div class="filter-header">
      <SortingFilter
        :selectedSort="filterStore.sortOrder"
        @sort="handleSort"
      />
    </div>

    <div class="filter-section">
      <FilterRadios
        :selectedFilter="filterStore.radioFilter"
        @filter="handleRadioFilter" />

      <PriceFilter
        :minPrice="filterStore.minPriceFilter"
        :maxPrice="filterStore.maxPriceFilter"
        @filter="handlePriceFilter" />

      <FilterAddress
        :addressFilter="filterStore.filterAddress"
        @filter="handleAddressFilter" />

      <div class="filter-map-container" v-if="!isMapPage">
        <h4>Area in map</h4>
        <div class="mini-map-wrapper">
          <MapComponent />
        </div>
        <div class="map-distance">
          <span>Distance</span>
          <span>{{ filterStore.filterAddress.range }} km</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.filter-heading {
  font-size: 1.2rem;
  font-weight: 600;
  margin-bottom: 1rem;
  color: #374151;
}

.filter-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.filter-container {
  padding: 1.5rem;
  background-color: #e6e6e6;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  width: 100%;
  box-sizing: border-box;
}

.filter-map-container {
  margin-top: 0;
}

.mini-map-wrapper {
  height: 400px;
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
  margin: 0.5rem 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.map-distance {
  display: flex;
  justify-content: space-between;
  margin-top: 0.5rem;
  font-size: 0.9rem;
  color: #666;
}

h4 {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  color: #333;
}

@media screen and (max-width: 768px) {
  .filter-container {
    padding: 1rem;
    width: 100%;
    box-sizing: border-box;
  }

  .filter-section {
    gap: 0.75rem;
  }
}
</style>
