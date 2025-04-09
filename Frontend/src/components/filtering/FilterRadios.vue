<script setup lang="ts">
/**
 * FilterRadios.vue
 *
 * Radio button filter component for selecting between all items, free items, or for-sale items.
 * Emits filter events when the selection changes.
 */
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

/**
 * Component props
 * @property {string} selectedFilter - Optional initial filter value
 */
const props = defineProps<{
  selectedFilter?: string
}>()

/**
 * Current selected radio button value
 * Default is 'all' to show all items
 */
const selectedValue = ref('all')

/**
 * Initialize component with provided prop on mount
 * Sets the selectedValue if a selectedFilter prop was provided
 */
onMounted(() => {
  if (props.selectedFilter) {
    selectedValue.value = props.selectedFilter
  }
})

/**
 * Define emitted events
 * 'filter' event sends the selected radio button value to parent component
 */
const emit = defineEmits<(event: 'filter', value: string) => void>()

/**
 * Handles radio button selection changes
 * Updates the selectedValue and emits a filter event with the new value
 * @param e - The change event from the radio button
 */
const filter = (e: Event) => {
  const target = e.target as HTMLInputElement | null
  if (target) {
    selectedValue.value = target.value
    emit('filter', target.value)
  }
}
</script>

<template>
  <!-- Main container for the radio button filters -->
  <div class="radio-filters">
    <!-- "Show All" option - displays all items -->
    <label class="filter-label">
      <input
        type="radio"
        name="show"
        value="all"
        :checked="selectedValue === 'all'"
        @change="filter"
      />
      <span>{{t('filter.showAll')}}</span>
    </label>

    <!-- "For Free" option - displays only free items -->
    <label class="filter-label">
      <input
        type="radio"
        name="show"
        value="free"
        :checked="selectedValue === 'free'"
        @change="filter"
      />
      <span>{{t('filter.forFree')}}</span>
    </label>

    <!-- "For Sale" option - displays only items for sale -->
    <label class="filter-label">
      <input
        type="radio"
        name="show"
        value="sale"
        :checked="selectedValue === 'sale'"
        @change="filter"
      />
      <span>{{t('filter.forSale')}}</span>
    </label>
  </div>
</template>

<style scoped>
.radio-filters {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  padding: 1rem;
  background-color: #fafafa;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.filter-label {
  display: flex;
  align-items: center;
  cursor: pointer;
  font-size: 1rem;
  color: #374151;
}

.filter-label input[type='radio'] {
  margin-right: 0.5rem;
}
</style>
