<script setup lang="ts">
import { useFilterStore } from '@/stores/filterStore';
import { useSearchStore } from '@/stores/searchStore.ts'
import { useUserStore } from '@/stores/userStore.ts';
import { useI18n } from 'vue-i18n';
import { useAuthStore } from '@/stores/auth.ts'

const filterStore = useFilterStore();
const searchStore = useSearchStore();
const authStore = useAuthStore();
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
  e.preventDefault();
  searchStore.searchItems(filterStore.searchFilter, authStore?.user?.id || 0);
}

const handleKeyDown = (e: KeyboardEvent) => {
  if (e.key === 'Enter') {
    search(e);
  }
}
</script>

<template>
  <div class="search-container">
    <form class="py-3 px-4 flex items-center form-full-width" @submit.prevent="search">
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
