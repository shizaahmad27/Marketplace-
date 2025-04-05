<script setup lang="ts">
import FilterRadios from '@/components/filtering/FilterRadios.vue'
import FilterAddress from '@/components/filtering/FilterAddress.vue'
import PriceFilter from '@/components/filtering/FilterPrice.vue'
import SortingFilter from '@/components/filtering/SortingFilter.vue'

import { computed, onMounted } from 'vue'
import { useItemStore } from '@/stores/itemStore'
import { useFilterStore } from '@/stores/filterStore'
import { useImageStore } from '@/stores/imageStore'

const itemStore = useItemStore()
const filterStore = useFilterStore()
const imageStore = useImageStore()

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

      <FilterAddress
        :addressFilter="filterStore.filterAddress"
        @filter="handleAddressFilter" />

      <PriceFilter
        :minPrice="filterStore.minPriceFilter"
        :maxPrice="filterStore.maxPriceFilter"
        @filter="handlePriceFilter" />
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
  background-color: #f9f9f9;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  width: 100%;
  box-sizing: border-box;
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
