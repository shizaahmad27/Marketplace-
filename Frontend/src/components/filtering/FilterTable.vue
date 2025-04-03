<script setup lang="ts">
import SearchForm from "@/components/filtering/SearchForm.vue";
import FilterDropdown from "@/components/filtering/FilterDropdown.vue";
import FilterRadios from "@/components/filtering/FilterRadios.vue";
import FilterLocation from "@/components/filtering/FilterLocation.vue";
import FilterAddress from "@/components/filtering/FilterAddress.vue";
import {computed, onMounted, ref} from "vue";
import { itemService } from "@/services/item/itemService";
import {Item} from "@/types/types.ts";
import PriceFilter from "@/components/filtering/FilterPrice.vue";

const items = ref<Item[]>([]);
const searchFilter = ref('');
const radioFilter = ref('');
const categoriesFilter = ref<string[]>([]);
const locationFilter = ref<string[]>([]);
const filterAddress = ref<{ address: string; range: number }>({ address: '', range: 1 });
const minPriceFilter = ref<number | null>(null);
const maxPriceFilter = ref<number | null>(null);

onMounted(async () => {
  try {
    items.value = await itemService.getItems();
  } catch (error) {
    console.error("Failed to fetch items:", error);
  }
});

const filteredItems = computed(() => {
  let filtered = [...items.value];

  switch (radioFilter.value) {
    case 'free':
      filtered = filtered.filter(item => item.price === 0);
      break;
    case 'sale':
      filtered = filtered.filter(item => item.status === "sale");
      break;
  }

  if (categoriesFilter.value.length) {
    filtered = filtered.filter(item =>
      categoriesFilter.value.includes(item.category.name)
    );
  }

  if (locationFilter.value.length) {
    filtered = filtered.filter(item =>
      locationFilter.value.includes(item.location)
    );
  }

  if (filterAddress.value.address.trim() !== '') {
    filtered = filtered.filter(item => {
      const distance = itemService.calculateDistance(
        item.location,
        filterAddress.value.address
      );
      return distance <= filterAddress.value.range;
    });
    filtered = filtered.filter(item =>
      item.location.toLowerCase().includes(filterAddress.value.address.toLowerCase())
    );
  }

  if (searchFilter.value !== '') {
    filtered = filtered.filter(item =>
      item.briefDescription.toLowerCase().includes(searchFilter.value.toLowerCase()) ||
      item.name.toLowerCase().includes(searchFilter.value.toLowerCase()));
  }

  const minPrice = minPriceFilter.value;
  if (minPrice !== null) {
    filtered = filtered.filter(item => item.price >= minPrice);
  }

  const maxPrice = maxPriceFilter.value;
  if (maxPrice !== null) {
    filtered = filtered.filter(item => item.price <= maxPrice);
  }

  return filtered;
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
        <FilterDropdown :items="items" @filter="(filter: string[]) => handleCheckboxFilter(filter)"/>
        <FilterLocation :items="items" @filter="(filter: string[]) => handleLocationFilter(filter)"/>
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
