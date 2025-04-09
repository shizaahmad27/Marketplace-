<script setup lang="ts">
/**
 * FilterPrice.vue
 *
 * Price range filter component that lets users set min and max price values.
 * Emits filter events when values change.
 */
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

/**
 * Component props definition
 * Accepts optional minimum and maximum price values
 */
const props = defineProps<{
  minPrice?: number | null
  maxPrice?: number | null
}>()

/**
 * Reactive references for the input values
 * These store the current state of the price filter inputs
 */
const minPriceInput = ref<number | null>(null)
const maxPriceInput = ref<number | null>(null)

/**
 * Initialize component with provided props on mount
 * Sets initial values from props with null fallback
 */
onMounted(() => {
  minPriceInput.value = props.minPrice ?? null
  maxPriceInput.value = props.maxPrice ?? null
})

/**
 * Define emitted events
 * 'filter' event sends the current min and max price values to parent component
 */
const emit = defineEmits<
  (
    event: 'filter',
    filter: {
      minPrice: number | null
      maxPrice: number | null
    },
  ) => void
>()

/**
 * Handles input changes for both price fields
 * Validates inputs and converts empty values to null
 * Triggers filter application after validation
 */
const handleInputChange = () => {
  if (minPriceInput.value === null || minPriceInput.value.toString() === '') {
    minPriceInput.value = null
  }

  if (maxPriceInput.value === null || maxPriceInput.value.toString() === '') {
    maxPriceInput.value = null
  }

  applyFilter()
}

/**
 * Emits the filter event with current price values
 * Called after any changes to trigger filtering in parent components
 */
const applyFilter = () => {
  emit('filter', {
    minPrice: minPriceInput.value,
    maxPrice: maxPriceInput.value,
  })
}

/**
 * Resets both price inputs to null and applies the cleared filter
 * Used when user clicks the clear button
 */
const clearFilter = () => {
  minPriceInput.value = null
  maxPriceInput.value = null
  applyFilter()
}
</script>

<template>
  <!-- Main price filter container -->
  <div class="price-filter">
    <!-- Minimum price input field -->
    <label for="min-price">{{t('filter.minPrice')}}:</label>
    <input
      id="min-price"
      type="number"
      v-model.number="minPriceInput"
      :placeholder="t('filter.minPrice')"
      @input="handleInputChange"
    />

    <!-- Maximum price input field -->
    <label for="max-price">{{t('filter.maxPrice')}}:</label>
    <input
      id="max-price"
      type="number"
      v-model.number="maxPriceInput"
      :placeholder="t('filter.maxPrice')"
      @input="handleInputChange"
    />

    <!-- Clear button - only shown when at least one filter is active -->
    <button @click="clearFilter" v-if="minPriceInput || maxPriceInput">{{t('filter.clearPriceFilter')}}</button>
  </div>
</template>

<style scoped>
.price-filter {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  padding: 1rem;
  background-color: #fafafa;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.price-filter label {
  font-size: 0.95rem;
  color: #374151;
}

.price-filter input {
  padding: 0.5rem;
  width: 100%;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 1rem;
}

.price-filter button {
  padding: 0.5rem;
  border-radius: 6px;
  cursor: pointer;
  background-color: #fff5f5;
  color: #e53e3e;
  border: 1px solid #fed7d7;
}

.price-filter button:hover {
  background-color: #fed7d7;
  color: #c53030;
}
</style>
