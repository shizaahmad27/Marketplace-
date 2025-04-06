<script setup lang="ts">
import { useFilterStore } from '@/stores/filterStore';

const filterStore = useFilterStore();

const emit = defineEmits(['search']);

const search = (e: Event) => {
  const target = e.target as HTMLInputElement;
  if (target) {
    filterStore.searchFilter = target.value;
    emit('search', target.value);
  }
};
</script>

<template>
  <div class="search-container">
    <form class="py-3 px-4 flex items-center" @submit.prevent>
      <label for="search-input" class="sr-only">Search</label>
      <div class="relative w-full">
        <input
          id="search-input"
          type="text"
          @input="search"
          :value="filterStore.searchFilter"
          placeholder="Search..."
          class="input-field"/>
      </div>
    </form>
  </div>
</template>

<style scoped>
.search-container {
  margin-top: 20px;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  width: 100%;
  position: relative;
}

.input-field {
  width: 100%;
  min-width: 1000px;
  padding: 0.75rem 1rem;
  font-size: 1rem;
  border: 2px solid #d1d5db;
  border-radius: 8px;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
}

.input-field:focus {
  border-color: #3b82f6;
  outline: none;
  box-shadow: 0 0 5px rgba(59, 130, 246, 0.5);
}
</style>
