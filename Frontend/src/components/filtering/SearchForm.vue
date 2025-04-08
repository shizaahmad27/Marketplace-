<script setup lang="ts">
import { useFilterStore } from '@/stores/filterStore';
import { useSearchStore } from '@/stores/searchStore.ts'
import { useUserStore } from '@/stores/userStore.ts';
import { ref } from 'vue'
import { useI18n } from 'vue-i18n';

const filterStore = useFilterStore();
const searchStore = useSearchStore();
const userStore = useUserStore();
const { t } = useI18n();

const emit = defineEmits(['search']);

const type = (e: Event) => {
  const target = e.target as HTMLInputElement;
  if (target) {
    filterStore.searchFilter = target.value;
    emit('search', target.value);
  }
};

const search = (e: Event) => {
  e.preventDefault(); // Prevent form submission
  searchStore.searchItems(filterStore.searchFilter, userStore?.user?.id || 0);
}

const handleKeyDown = (e: KeyboardEvent) => {
  if (e.key === 'Enter') {
    search(e);
  }
}
</script>

<template>
  <div class="search-container">
    <form class="py-3 px-4 flex items-center" @submit.prevent="search">
      <label for="search-input" class="sr-only">{{ t('search.placeholder') }}</label>
      <div class="relative w-full">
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
