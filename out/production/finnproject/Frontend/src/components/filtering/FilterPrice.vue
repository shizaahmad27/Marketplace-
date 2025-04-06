<template>
  <div class="price-filter">
    <label for="min-price">Min Price:</label>
    <input
      id="min-price"
      type="number"
      v-model.number="minPrice"
      :placeholder="'Min price'"
      @input="applyFilter"
    />

    <label for="max-price">Max Price:</label>
    <input
      id="max-price"
      type="number"
      v-model.number="maxPrice"
      :placeholder="'Max price'"
      @input="applyFilter"
    />

    <button @click="clearFilter" v-if="minPrice || maxPrice">Clear Price Filter</button>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';

const minPrice = ref<number | null>(null);
const maxPrice = ref<number | null>(null);

const emit = defineEmits<{
  (event: 'filter', filter: { minPrice: number | null; maxPrice: number | null }): void;
}>();

const applyFilter = () => {
  emit('filter', {
    minPrice: minPrice.value,
    maxPrice: maxPrice.value,
  });
};

const clearFilter = () => {
  minPrice.value = null;
  maxPrice.value = null;
  applyFilter(); // Emit empty filter to reset
};
</script>

<style scoped>
.price-filter {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  padding: 1rem;
  background-color: #fafafa;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.price-filter label {
  font-size: 0.95rem;
  color: #374151;
}

.price-filter input {
  padding: 0.5rem;
  width: 100%;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 1rem;
}

.price-filter button {
  background-color: #ef4444;
  color: #fff;
  border: none;
  padding: 0.5rem;
  border-radius: 6px;
  cursor: pointer;
}

.price-filter button:hover {
  background-color: #dc2626;
}
</style>
