<script setup lang="ts">
/**
 * SearchForm.vue
 *
 * Search input form that allows users to search for items.
 * Connects with filter, search, and user stores.
 */
import { useFilterStore } from '@/stores/filterStore';
import { useSearchStore } from '@/stores/searchStore.ts'
import { useUserStore } from '@/stores/userStore.ts';
import { useI18n } from 'vue-i18n';
import { useAuthStore } from '@/stores/auth.ts'

const filterStore = useFilterStore();
const searchStore = useSearchStore();
const authStore = useAuthStore();
const { t } = useI18n();

/**
 * Define emitted events
 * 'search' event is emitted when search text changes
 */
const emit = defineEmits(['search']);

/**
 * Handles input typing in the search field
 * Updates the search filter in the store and emits search event
 * @param e Input event from the search field
 */
const type = (e: Event) => {
  const target = e.target as HTMLInputElement;
  if (target) {
    filterStore.searchFilter = target.value;
    emit('search', target.value);
  }
};

/**
 * Executes the search when form is submitted
 * Calls searchItems method from search store with current filter and user ID
 * @param e Submit event from the form
 */
const search = (e: Event) => {
  e.preventDefault();
  searchStore.searchItems(filterStore.searchFilter, authStore?.user?.id || 0);
}

/**
 * Handles Enter key press in the search field
 * Triggers the search function when Enter is pressed
 * @param e Keyboard event from the search field
 */
const handleKeyDown = (e: KeyboardEvent) => {
  if (e.key === 'Enter') {
    search(e);
  }
}
</script>

<template>
  <!-- Main search container -->
  <div class="search-container">
    <!-- Search form with submit handler -->
    <form class="py-3 px-4 flex items-center form-full-width" @submit.prevent="search">
      <!-- Accessibility label (screen reader only) -->
      <label for="search-input" class="sr-only">{{ t('search.placeholder') }}</label>

      <!-- Input wrapper with relative positioning -->
      <div class="relative w-full">
        <!-- Search input field -->
        <input
          id="search-input"
          type="text"
          @input="type"
          @keydown="handleKeyDown"
          :value="filterStore.searchFilter"
          :placeholder="t('search.placeholder')"
          class="input-field"/>
      </div>
    </form>
  </div>
</template>


<style scoped>
.form-full-width {
  width: 100%;
}

.search-container {
  margin-top: 2%;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  width: 100%;
  position: relative;
}

.input-field {
  width: 100%;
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
