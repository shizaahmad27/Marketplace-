<script setup lang="ts">
import { computed, ref } from "vue";
import { useFilterStore } from "@/stores/filterStore";

const show = ref(false);
const filterStore = useFilterStore();

const categories = computed(() => filterStore.availableCategories);

const selectedCategory = computed({
  get: () => {
    return filterStore.categoryFilter.length > 0 ? filterStore.categoryFilter[0] : null;
  },
  set: (value: string | null) => {
    filterStore.categoryFilter = value ? [value] : [];
  }
});

const selectCategory = (e: Event) => {
  const target = e.target as HTMLInputElement;
  selectedCategory.value = target.value;
};

const clearSelection = () => {
  filterStore.categoryFilter = [];
};
</script>

<template>
  <div class="filter-container">
    <button @click="show = !show" class="filter-button">
      Filter by Category {{ selectedCategory ? `(${selectedCategory})` : '' }}
    </button>
    <div v-if="show" class="filter-dropdown">
      <h6 class="filter-title">Categories</h6>
      <ul class="filter-list">
        <li v-for="category in categories" :key="category">
          <input
            :id="`category_${category}`"
            @change="selectCategory"
            type="radio"
            name="categoryRadio"
            :value="category"
            :checked="selectedCategory === category"
            class="filter-radio"
          />
          <label
            :for="`category_${category}`"
            class="filter-label">
            {{ category }}
          </label>
        </li>
      </ul>
      <div class="filter-actions" v-if="categories.length > 0">
        <button
          @click="clearSelection"
          class="clear-btn"
          :disabled="!selectedCategory">
          Clear Selection
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.filter-container {
  position: relative;
  width: 100%;
  margin-bottom: 0.75rem;
}

.filter-button {
  width: 100%;
  padding: 0.75rem 1rem;
  font-size: 1rem;
  background-color: #3b82f6;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  transition: background-color 0.2s;
  margin-bottom: 0;
}

.filter-button.open {
  border-bottom-left-radius: 0;
  border-bottom-right-radius: 0;
}

.filter-button:hover {
  background-color: #2563eb;
}

.filter-dropdown {
  position: absolute;
  top: 100%;
  left: 0;
  z-index: 10;
  width: 100%;
  padding: 0.75rem;
  background-color: #fff;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  max-height: 300px;
  overflow-y: auto;
  border-top: 1px solid #e5e7eb;
  margin-top: -1px;
}

.filter-title {
  margin-bottom: 0.5rem;
  font-size: 1rem;
  font-weight: bold;
  color: #1f2937;
}

.filter-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.filter-list li {
  display: flex;
  align-items: center;
  margin-bottom: 0.5rem;
}

.filter-radio {
  width: 16px;
  height: 16px;
  margin-right: 0.5rem;
  cursor: pointer;
}

.filter-label {
  font-size: 0.9rem;
  color: #374151;
  cursor: pointer;
  flex-grow: 1;
}

.filter-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 0.75rem;
  padding-top: 0.75rem;
  border-top: 1px solid #e5e7eb;
}

.clear-btn {
  background-color: #f3f4f6;
  color: #4b5563;
  border: none;
  border-radius: 4px;
  padding: 0.4rem 0.75rem;
  font-size: 0.8rem;
  cursor: pointer;
  transition: background-color 0.2s;
}

.clear-btn:hover:not(:disabled) {
  background-color: #e5e7eb;
}

.clear-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
