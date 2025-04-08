<template>
  <div class="price-filter">
    <label for="min-price">Min Price:</label>
    <input
      id="min-price"
      type="number"
      v-model.number="minPriceInput"
      :placeholder="'Min price'"
      @input="handleInputChange"
    />

    <label for="max-price">Max Price:</label>
    <input
      id="max-price"
      type="number"
      v-model.number="maxPriceInput"
      :placeholder="'Max price'"
      @input="handleInputChange"
    />

    <button @click="clearFilter" v-if="minPriceInput || maxPriceInput">Clear Price Filter</button>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';

const props = defineProps<{
  minPrice?: number | null;
  maxPrice?: number | null;
}>();

const minPriceInput = ref<number | null>(null);
const maxPriceInput = ref<number | null>(null);

onMounted(() => {
  minPriceInput.value = props.minPrice ?? null;
  maxPriceInput.value = props.maxPrice ?? null;
});

const emit = defineEmits<{
  (event: 'filter', filter: { minPrice: number | null; maxPrice: number | null }): void;
}>();

const handleInputChange = () => {
  if (minPriceInput.value === null || minPriceInput.value.toString() === '') {
    minPriceInput.value = null;
  }

  if (maxPriceInput.value === null || maxPriceInput.value.toString() === '') {
    maxPriceInput.value = null;
  }

  applyFilter();
};

const applyFilter = () => {
  emit('filter', {
    minPrice: minPriceInput.value,
    maxPrice: maxPriceInput.value,
  });
};

const clearFilter = () => {
  minPriceInput.value = null;
  maxPriceInput.value = null;
  applyFilter();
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
  padding: 0.5rem;
  border-radius: 6px;
  cursor: pointer;
  background-color: #fff5f5;
  color: #e53e3e;
  border: 1px solid #fed7d7;
}

.price-filter button:hover {
  background-color: #fed7d7;
  color: #c53030;
}

</style>
