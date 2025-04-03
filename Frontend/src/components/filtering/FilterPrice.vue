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
  gap: 10px;
}

input {
  padding: 8px;
  margin: 5px 0;
  width: 100px;
}

button {
  background-color: #5f92b6;
  color: white;
  border: none;
  padding: 5px 10px;
  cursor: pointer;
}

button:hover {
  background-color: #2c57b3;
}
</style>
