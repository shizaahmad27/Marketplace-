<script setup lang="ts">
/**
 * SearchForm.vue
 *
 * Search input form that allows users to search for items.
 * Connects with filter, search, and user stores.
 */
import { useFilterStore } from '@/stores/filterStore';
import { useSearchStore } from '@/stores/searchStore.ts'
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
 * Also removes focus from the input field
 * @param e Submit event from the form
 */
const search = (e: Event) => {
  e.preventDefault();

  // Remove focus from the input when search is submitted
  const inputElement = document.getElementById('search-input');
  if (inputElement) {
    inputElement.blur();
  }

  searchStore.searchItems(filterStore.searchFilter, authStore?.user?.id || 0);
}

/**
 * Handles Enter key press in the search field
 * Triggers the search function when Enter is pressed and removes focus
 * @param e Keyboard event from the search field
 */
const handleKeyDown = (e: KeyboardEvent) => {
  if (e.key === 'Enter') {
    // Blur the input to remove focus
    (e.target as HTMLInputElement).blur();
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

      <!-- Search input and button container -->
      <div class="search-input-container">
        <!-- Search input field -->
        <input
          id="search-input"
          type="text"
          @input="type"
          @keydown="handleKeyDown"
          :value="filterStore.searchFilter"
          :placeholder="t('search.placeholder')"
          class="input-field"/>

        <!-- Search button -->
        <button
          type="submit"
          class="style-button search-button"
          aria-label="Search">
          {{ t('general.search') }}
        </button>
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
  width: 100%;
  position: relative;
}

.search-input-container {
  display: flex;
  width: 100%;
  position: relative;
}

.input-field {
  flex: 1;
  padding: 0.75rem 1rem;
  font-size: 1rem;
  border: 2px solid #d1d5db;
  border-radius: 20px;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
}

.input-field:focus {
  border-color: #3b82f6;
  outline: none;
  box-shadow: 0 0 5px rgba(59, 130, 246, 0.5);
}

.search-button {
  color: white;
  background-color: #3498db;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  white-space: nowrap;
  border-radius: 20px;
}

.search-button:hover {
  background-color: #7fc3f1;
  color: black;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
}

.search-button:focus {
  outline: none;
  background-color: #3A6EA5;
  font-weight: 500;
}

@media (max-width: 640px) {
  .search-input-container {
    flex-direction: row;
  }

  .input-field {
    flex: 1;
    padding: 0.5rem 0.75rem;
    font-size: 0.875rem;
  }

  .search-button {
    padding: 0.5rem 0.75rem;
    font-size: 0.875rem;
    min-width: 4rem;
  }
}

@media (max-width: 400px) {
  .input-field {
    padding: 0.4rem 0.5rem;
    font-size: 0.8rem;
  }

  .search-button {
    padding: 0.4rem 0.5rem;
    font-size: 0.8rem;
  }
}
</style>
