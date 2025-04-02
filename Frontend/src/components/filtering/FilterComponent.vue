<template>
  <div class="filter-container">
    <div>
      <p>Select Categories:</p>
      <!-- Loop through categories and render checkboxes -->
      <label v-for="category in categories" :key="category">
        <input type="checkbox" v-model="filters.categories" :value="category" />
        {{ category }}
      </label>
    </div>

    <input v-model="filters.location" placeholder="Location" class="input-field" />

    <label>Price Range: {{ filters.minPrice }} - {{ filters.maxPrice }}</label>
    <input type="range" v-model.number="filters.minPrice" min="0" max="10000" class="range-slider" />
    <input type="range" v-model.number="filters.maxPrice" min="0" max="10000" class="range-slider" />

    <button @click="applyFilters" class="apply-button">Apply Filters</button>

    <div v-if="filteredItems.length" class="items-container">
      <div v-for="item in filteredItems" :key="item.id" class="item">
        <p>{{ item.name }} - {{ item.price }}</p>
      </div>
    </div>
    <p v-else class="no-items">No items found.</p>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';

// Sample data for categories and items
const categories = ref<string[]>(['Electronics', 'Furniture', 'Clothing', 'Books']);
const filters = ref({
  categories: [] as string[],
  location: '',
  minPrice: 0,
  maxPrice: 10000,
});
const items = ref([
  { id: 1, name: 'Laptop', price: 1000 },
  { id: 2, name: 'Sofa', price: 500 },
  { id: 3, name: 'T-shirt', price: 25 },
  { id: 4, name: 'Book', price: 15 },
]);

const filteredItems = computed(() => {
  return items.value.filter(item => {
    const inCategory = filters.value.categories.length === 0 || filters.value.categories.includes(item.name);
    const inPriceRange = item.price >= filters.value.minPrice && item.price <= filters.value.maxPrice;
    return inCategory && inPriceRange;
  });
});

const applyFilters = () => {
  // For now, apply filters is just using the filteredItems computed property
  console.log('Filters applied:', filters.value);
};
</script>

<style scoped>
.filter-container {
  padding: 16px;
  background: #f9f9f9;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  max-width: 600px;
  margin: auto;
}
.input-field {
  width: 100%;
  padding: 8px;
  margin-top: 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
}
.range-slider {
  width: 100%;
  margin: 8px 0;
}
.apply-button {
  display: block;
  width: 100%;
  padding: 10px;
  background: #007bff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 10px;
}
.apply-button:hover {
  background: #0056b3;
}
.items-container {
  margin-top: 16px;
}
.item {
  padding: 10px;
  background: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  margin-bottom: 8px;
}
.no-items {
  text-align: center;
  color: #888;
}
</style>
