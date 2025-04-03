<script setup lang="ts">
import SearchForm from "@/components/filtering/SearchForm.vue";
import FilterDropdown from "@/components/filtering/FilterDropdown.vue";
import FilterRadios from "@/components/filtering/FilterRadios.vue";
import FilterLocation from "@/components/filtering/FilterLocation.vue";
import FilterAddress from "@/components/filtering/FilterAddress.vue";
import PriceFilter from "@/components/filtering/FilterPrice.vue";

import { onMounted } from "vue";
import { useItemStore } from "@/stores/itemStore";
import { useFilterStore } from "@/stores/filterStore";

const itemStore = useItemStore();
const filterStore = useFilterStore();

onMounted(async () => {
  await itemStore.fetchItems();
});

const handleSearch = (search: string) => {
  searchFilter.value = search;
};

const handleRadioFilter = (filter: string) => {
  radioFilter.value = filter;
};

const handleCheckboxFilter = (filter: string[]) => {
  categoriesFilter.value = filter;
};

const handleLocationFilter = (filter: string[]) => {
  locationFilter.value = filter;
};

const handleAddressFilter = (filter: { address: string; range: number }) => {
  filterAddress.value = filter;
};

const handlePriceFilter = (filter: { minPrice: number | null, maxPrice: number | null }) => {
  minPriceFilter.value = filter.minPrice;
  maxPriceFilter.value = filter.maxPrice;
}
</script>

<template>
  <div class="container">
    <div class="header">
      <SearchForm @search="handleSearch"/>
      <div class="filter-section">
        <FilterRadios @filter="handleRadioFilter"/>
        <FilterDropdown @filter="handleCheckboxFilter"/>
        <FilterLocation @filter="handleLocationFilter"/>
        <FilterAddress @filter="handleAddressFilter"/>
        <PriceFilter @filter="handlePriceFilter" />
      </div>
    </div>

    <!--    <div v-if="filteredItems.length > 0" class="filtered-items">
          <div v-for="item in filteredItems" :key="item.id" class="item-card">
            <h3>{{ item.name }}</h3>
            <p>{{ item.briefDescription }}</p>
            <p>Price: ${{ item.price }}</p>
            <p>Status: {{ item.status }}</p>
            <p>Category: {{ item.category.name }}</p>
            <p>Location: {{ item.location }}</p>
          </div>
        </div>
        <div v-else>
          <p>No items found.</p>
        </div>-->
  </div>
</template>

<style scoped>
.container {
  padding: 16px;
  background: #f9f9f9;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  max-width: 250px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.header {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
  @apply flex items-center justify-between;
}

.filter-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
  @apply flex items-center justify-end text-sm font-semibold;
}

.filtered-items {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.item-card {
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 5px;
  background-color: #f9f9f9;
}

.item-card h3 {
  margin: 0;
  font-size: 1.2em;
}

.item-card p {
  margin: 5px 0;
  font-size: 0.9em;
}
</style>
