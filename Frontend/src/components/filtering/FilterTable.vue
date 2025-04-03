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
  filterStore.searchFilter = search;
};

const handleRadioFilter = (filter: string) => {
  filterStore.radioFilter = filter;
};

const handleCheckboxFilter = (filter: string[]) => {
  filterStore.categoriesFilter = filter;
};

const handleLocationFilter = (filter: string[]) => {
  filterStore.locationFilter = filter;
};

const handleAddressFilter = (filter: { address: string; range: number }) => {
  filterStore.filterAddress = filter;
};

const handlePriceFilter = (filter: { minPrice: number | null, maxPrice: number | null }) => {
  filterStore.minPriceFilter = filter.minPrice;
  filterStore.maxPriceFilter = filter.maxPrice;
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
  padding: 1.5rem;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  max-width: 300px;
}

.header {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.filter-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}
</style>
