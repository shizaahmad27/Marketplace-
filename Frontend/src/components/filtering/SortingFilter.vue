<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';

const sortOptions = [
  { value: 'relevant', label: 'Most relevant' },
  { value: 'newest', label: 'Newest first' },
  { value: 'oldest', label: 'Oldest first' },
  { value: 'nearest', label: 'Nearest' },
  { value: 'price_high_low', label: 'Price high-low' },
  { value: 'price_low_high', label: 'Price low-high' },
];

const props = defineProps<{
  selectedSort?: string;
}>();

const isDropdownOpen = ref(false);
const selectedSortOption = ref('relevant');

onMounted(() => {
  if (props.selectedSort) {
    selectedSortOption.value = props.selectedSort;
  }
});

watch(() => props.selectedSort, (newValue) => {
  if (newValue && newValue !== selectedSortOption.value) {
    selectedSortOption.value = newValue;
  }
});

const emit = defineEmits<{
  (event: 'sort', value: string): void;
}>();

const toggleDropdown = () => {
  isDropdownOpen.value = !isDropdownOpen.value;
};

const selectOption = (sortValue: string) => {
  selectedSortOption.value = sortValue;
  isDropdownOpen.value = false;
  console.log('Emitting sort event with value:', sortValue);
  emit('sort', sortValue);
};

const getSelectedLabel = () => {
  const option = sortOptions.find(opt => opt.value === selectedSortOption.value);
  return option ? option.label : 'Mest relevant';
};
</script>

<template>
  <div class="sorting-filter">
    <div class="dropdown-container">
      <button @click="toggleDropdown" class="dropdown-button">
        {{ getSelectedLabel() }}
        <span class="dropdown-arrow">{{ isDropdownOpen ? '▲' : '▼' }}</span>
      </button>

      <div v-if="isDropdownOpen" class="dropdown-menu">
        <div
          v-for="option in sortOptions"
          :key="option.value"
          @click="selectOption(option.value)"
          class="dropdown-item"
          :class="{ 'selected': selectedSortOption === option.value }"
        >
          <span v-if="selectedSortOption === option.value" class="check-mark">✓</span>
          {{ option.label }}
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.sorting-filter {
  position: relative;
  display: inline-block;
}

.dropdown-container {
  position: relative;
}

.dropdown-button {
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 8px 12px;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-width: 150px;
  text-align: left;
}

.dropdown-button:hover {
  background-color: #eaeaea;
}

.dropdown-arrow {
  margin-left: 8px;
  font-size: 10px;
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  left: 0;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 200px;
  z-index: 10;
}

.dropdown-item {
  padding: 10px 12px;
  cursor: pointer;
  display: flex;
  align-items: center;
}

.dropdown-item:hover {
  background-color: #f5f5f5;
}

.dropdown-item.selected {
  font-weight: 500;
}

.check-mark {
  margin-right: 8px;
  font-weight: bold;
}
</style>
