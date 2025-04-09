<script setup lang="ts">
/**
 * FilterAddress.vue
 *
 * Address filter component with distance range selector.
 * Lets users filter items by location using an address and radius.
 * Works with the global filter store.
*/

import { ref, watch, onMounted } from 'vue';
import { useFilterStore } from '@/stores/filterStore';
import { useI18n } from 'vue-i18n';

const { t } = useI18n();

/**
 * Component Props
 * Optional addressFilter object containing initial address and range values
 */
const props = defineProps<{
  addressFilter?: { address: string; range: number }
}>();

// Access the filter store for managing global filter state
const filterStore = useFilterStore();

// Reactive variables for component state
// address: The confirmed address that is actively filtering results
const address = ref('');

// tempAddress: Temporary address value that updates as the user types
const tempAddress = ref('');

// range: Distance range in km for the address filter
const range = ref(1);

/**
 * Initialize component with provided props on mount
 * If addressFilter is provided, set initial values for address and range
 */
onMounted(() => {
  if (props.addressFilter) {
    address.value = props.addressFilter.address;
    tempAddress.value = props.addressFilter.address;
    range.value = props.addressFilter.range;
  }
});

/**
 * Watch for changes to the range slider
 * When range changes, update the filter store with the new range value
 */
watch(range, (newRange) => {
  filterStore.filterAddress = {
    address: address.value,
    range: newRange
  };
});

/**
 * Watch for changes to the temporary address input
 * Clear the filter when the input is emptied
 */
watch(tempAddress, (newValue) => {
  if (newValue === '') {
    address.value = '';
    filterStore.filterAddress = {
      address: '',
      range: range.value
    };
  }
});

/**
 * Handle Enter key press in the address input
 * Applies the current tempAddress as the actual filter value
 * @param event - Keyboard event
 */
const handleEnterKey = (event: KeyboardEvent) => {
  if (event.key === 'Enter') {
    address.value = tempAddress.value;
    filterStore.filterAddress = {
      address: address.value,
      range: range.value
    };
  }
};

/**
 * Handle form submission via button click
 * Applies the current tempAddress as the actual filter value
 */
const handleSubmit = () => {
  address.value = tempAddress.value;
  filterStore.filterAddress = {
    address: address.value,
    range: range.value
  };
};

/**
 * Clear the address filter
 * Resets both the temporary and confirmed address values
 * Updates the filter store to reflect the cleared address
 */
const clearAddress = () => {
  tempAddress.value = '';
  address.value = '';
  filterStore.filterAddress = {
    address: '',
    range: range.value
  };
};
</script>

<template>
  <!-- Main address filter container -->
  <div class="address-filter">
    <!-- Input container with search and clear buttons -->
    <div class="input-container">
      <input
        type="text"
        v-model="tempAddress"
        @keyup="handleEnterKey"
        :placeholder="t('filter.addressPlaceholder')"
        class="input-field"
      />
      <!-- Clear button - only appears when there's text to clear -->
      <button v-if="tempAddress" @click="clearAddress" class="clear-button">
        ✕
      </button>
      <!-- Search button to confirm address filter -->
      <button @click="handleSubmit" class="search-button">
        <span class="search-icon">🔍</span>
      </button>
    </div>
    <!-- Range slider for adjusting the distance filter -->
    <div class="slider-group">
      <label for="range-slider">{{t('filter.range')}} {{ range }} {{t('filter.km')}}</label>
      <input
        id="range-slider"
        type="range"
        min="1"
        max="100"
        v-model.number="range"
      />
    </div>
  </div>
</template>

<style scoped>
.address-filter {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  padding: 1rem;
  background-color: #fafafa;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.input-container {
  position: relative;
  width: 100%;
}

.input-field {
  width: 100%;
  padding: 0.75rem 2.5rem 0.75rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 1rem;
}

.search-button {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #6b7280;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
}

.search-button:hover {
  background-color: rgba(0, 0, 0, 0.5);
  color: #3b82f6;
}

.clear-button {
  position: absolute;
  right: 40px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #6b7280;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
}

.clear-button:hover {
  background-color: rgba(0, 0, 0, 0.1);
  color: #ef4444;
}

.search-icon {
  font-size: 1rem;
}

.slider-group {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}
</style>
