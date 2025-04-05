<script setup lang="ts">
import SearchForm from '@/components/filtering/SearchForm.vue'
import FilterDropdown from '@/components/filtering/FilterDropdown.vue'
import FilterRadios from '@/components/filtering/FilterRadios.vue'
import FilterLocation from '@/components/filtering/FilterLocation.vue'
import FilterAddress from '@/components/filtering/FilterAddress.vue'
import PriceFilter from '@/components/filtering/FilterPrice.vue'
import ItemList from '@/components/ItemList.vue'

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

const handleSearch = (search: string) => {
  filterStore.searchFilter = search
}


const handleRadioFilter = (filter: string) => {
  filterStore.radioFilter = filter
}

const handleCheckboxFilter = (filter: string[]) => {
  filterStore.categoriesFilter = filter
}

const handleLocationFilter = (filter: string[]) => {
  filterStore.locationFilter = filter
}

const handleAddressFilter = (filter: { address: string; range: number }) => {
  filterStore.filterAddress = filter
}

const handlePriceFilter = (filter: { minPrice: number | null; maxPrice: number | null }) => {
  filterStore.minPriceFilter = filter.minPrice
  filterStore.maxPriceFilter = filter.maxPrice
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
    <SearchForm @search="handleSearch" />
    <div class="filter-section">
      <FilterRadios @filter="handleRadioFilter" />
      <FilterDropdown @filter="handleCheckboxFilter" />
      <FilterLocation @filter="handleLocationFilter" />
      <FilterAddress @filter="handleAddressFilter" />
      <PriceFilter @filter="handlePriceFilter" />
    </div>
  </div>
</template>

<style scoped>
.filter-section {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.filter-container {
  padding: 1rem;
  background-color: #f9f9f9;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  width: 100%;
  box-sizing: border-box;
}

@media screen and (max-width: 768px) {
  .filter-container {
    padding: 0.75rem;
    width: 100%;
    box-sizing: border-box;
  }

  .filter-section {
    gap: 0.5rem;
  }

  .filter-container input,
  .filter-container select,
  .filter-container button {
    width: 100%;
    box-sizing: border-box;
    margin-bottom: 0.5rem;
  }
}
</style>
