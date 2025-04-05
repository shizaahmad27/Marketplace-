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
  <table class="layout-table">
    <tr>
      <td class="filter-cell">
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
      </td>
      <td class="item-cell">
        <ItemList :items=displayItems />
      </td>
    </tr>
  </table>
</template>

<style scoped>
.filter-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.filter-container {
  padding: 1rem;
  background-color: #f9f9f9;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.layout-table {
  width: 100%;
  border-collapse: collapse;
}

.filter-cell {
  vertical-align: top;
  padding: 1rem;
  width: 30%;
  border-right: 1px solid #ddd;
}

.item-cell {
  vertical-align: top;
  padding: 1rem;
  width: 70%;
}

/* Optional: adjust the layout in smaller screens */
@media screen and (max-width: 768px) {
  .layout-table,
  .layout-table tr,
  .layout-table td {
    display: block;
    width: 100%;
  }

  .filter-cell {
    border-right: none;
    border-bottom: 1px solid #ddd;
  }
}
</style>
