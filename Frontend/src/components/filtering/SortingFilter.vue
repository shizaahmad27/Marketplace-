<script setup lang="ts">
/**
 * SortingFilter.vue
 *
 * Dropdown component for selecting item sort order.
 * Provides multiple sorting options and emits events when selection changes.
 */
import {ref, onMounted, watch, computed} from 'vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

interface SortOption {
  value: string;
  label: string;
}
/**
 * Available sorting options with their values and display labels
 */
const sortOptions = computed((): SortOption[] => [
  { value: 'newest', label: t('filter.newestFirst') },
  { value: 'oldest', label: t('filter.oldestFirst') },
  { value: 'nearest', label: t('filter.nearest') },
  { value: 'price_high_low', label: t('filter.priceHighToLow') },
  { value: 'price_low_high', label: t('filter.priceLowToHigh') },
])

/**
 * Component props
 * @property {string} selectedSort - Optional initial sort option
 */
const props = defineProps<{
  selectedSort?: string
}>()

/**
 * Reactive state variables
 * Track dropdown visibility and current selection
 */
const isDropdownOpen = ref(false)
const selectedSortOption = ref('price_low_high')

/**
 * Initialize component with provided prop on mount
 * Sets the selected sort option if provided in props
 */
onMounted(() => {
  if (props.selectedSort) {
    selectedSortOption.value = props.selectedSort
  }
})

/**
 * Watch for changes to the selectedSort prop
 * Updates the local state when prop changes externally
 */
watch(
  () => props.selectedSort,
  (newValue) => {
    if (newValue && newValue !== selectedSortOption.value) {
      selectedSortOption.value = newValue
    }
  },
)

/**
 * Define emitted events
 * 'sort' event sends the selected sort value to parent component
 */
const emit = defineEmits<(event: 'sort', value: string) => void>()

/**
 * Toggles the dropdown menu visibility
 */
const toggleDropdown = () => {
  isDropdownOpen.value = !isDropdownOpen.value
}

/**
 * Handles selection of a sort option
 * Updates the selected option, closes the dropdown, and emits sort event
 * @param sortValue - The value of the selected sort option
 */
const selectOption = (sortValue: string) => {
  selectedSortOption.value = sortValue
  isDropdownOpen.value = false
  console.log('Emitting sort event with value:', sortValue)
  emit('sort', sortValue)
}

/**
 * Gets the display label for the currently selected sort option
 * @returns The label of the selected option or default text
 */
const selectedLabel = computed((): string => {
  const option = sortOptions.value.find((opt) => opt.value === selectedSortOption.value)
  return option ? option.label : t('filter.priceLowToHigh')
})
</script>

<template>
  <!-- Main sorting filter container -->
  <div class="sorting-filter">
    <div class="dropdown-container">
      <!-- Button to toggle the dropdown visibility -->
      <button @click="toggleDropdown" class="style-button dropdown-button">
        <!-- Display current sort option label -->
        {{ selectedLabel }}
        <!-- Arrow indicator showing dropdown state -->
        <span class="dropdown-arrow">{{ isDropdownOpen ? '▲' : '▼' }}</span>
      </button>

      <!-- Dropdown menu with sort options -->
      <div v-if="isDropdownOpen" class="dropdown-menu">
        <!-- List of sort options -->
        <div
          v-for="option in sortOptions"
          :key="option.value"
          @click="selectOption(option.value)"
          class="dropdown-item"
          :class="{ 'selected': selectedSortOption === option.value }"
        >
          <!-- Checkmark for the currently selected option -->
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
  justify-content: space-between;
  min-width: 150px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.dropdown-button:hover {
  background-color: #eaeaea;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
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
