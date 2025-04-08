<template>
  <div class="search-container">
    <div class="search-bar">
      <input
        type="text"
        v-model="searchQuery"
        :placeholder="$t(placeholderKey)"
        class="search-input"
        @input="onInput"
        @keyup.enter="onSubmit"
      />
      <button
        v-if="searchQuery"
        class="clear-button"
        @click="clearSearch"
      >
        <SearchX class="clear-search-icon" />
      </button>
    </div>
    <button
      v-if="showSearchButton"
      class="search-button"
      @click="onSubmit"
    >
      {{ $t('search.button') }}
    </button>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useI18n } from 'vue-i18n';
import { SearchX } from 'lucide-vue-next';

const { t } = useI18n();

// Define props
interface Props {
  placeholder?: string;
  placeholderKey?: string;
  showSearchButton?: boolean;
  debounceTime?: number;
}

const props = withDefaults(defineProps<Props>(), {
  placeholder: 'Search...',
  placeholderKey: 'search.placeholder',
  showSearchButton: true,
  debounceTime: 300
});

// Define emits
const emit = defineEmits<{
  (e: 'search', query: string): void
  (e: 'input', query: string): void
  (e: 'clear'): void
}>();

// Component state
const searchQuery = ref<string>('');
let debounceTimeout: ReturnType<typeof setTimeout> | null = null;

// Methods
const onInput = () => {
  emit('input', searchQuery.value);

  // Debounce search events
  if (debounceTimeout) clearTimeout(debounceTimeout);
  debounceTimeout = setTimeout(() => {
    emit('search', searchQuery.value);
  }, props.debounceTime);
};

const onSubmit = () => {
  if (debounceTimeout) clearTimeout(debounceTimeout);
  emit('search', searchQuery.value);
};

const clearSearch = () => {
  searchQuery.value = '';
  emit('clear');
  emit('search', '');
};

defineOptions({
  name: 'Searchbar',
});
</script>

<style scoped>
.search-container {
  margin-top: 10px;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  width: 100%;
  position: relative;
}

.search-bar {
  position: relative;
  width: 100%;
  display: flex;
  align-items: center;
  flex-grow: 1;
  background-color: #f5f5f5;
  border-radius: 8px;
  overflow: visible;
  border: 1px solid #ddd;
  transition: all 0.3s ease;
}

.search-bar:focus-within {
  border-color: #4a90e2;
  box-shadow: 0 0 0 2px rgba(74, 144, 226, 0.2);
}

.search-input {
  width: 100%;
  padding: 10px 10px 10px 36px;
  border: none;
  outline: none;
  font-size: 16px;
  background: transparent;
}

.clear-button {
  background: none;
  border: none;
  color: #777;
  cursor: pointer;
  padding: 0 10px;
  font-size: 14px;
}

.clear-button:hover {
  color: #333;
}

.search-button {
  padding: 0 16px;
  height: 42px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.3s ease;
}

.search-button:hover {
  background-color: #3a80d2;
}

.search-button:active {
  background-color: #2a70c2;
}
</style>
