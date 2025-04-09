<script setup lang="ts">
/**
 * FilterTable.vue
 *
 * Main filter container component that assembles all filtering options.
 * Manages filter state and communicates with the global filter store.
 */
import FilterRadios from '@/components/filtering/FilterRadios.vue'
import FilterAddress from '@/components/filtering/FilterAddress.vue'
import PriceFilter from '@/components/filtering/FilterPrice.vue'
import SortingFilter from '@/components/filtering/SortingFilter.vue'
import MapComponent from '@/components/map/MapComponent.vue'
import FilterDropdown from '@/components/filtering/FilterDropdown.vue'
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useFilterStore } from '@/stores/filterStore'
import { useI18n } from 'vue-i18n'

const route = useRoute()
const filterStore = useFilterStore()
const { t } = useI18n()

/**
 * Computed property to determine if we're on the map page
 * Used to conditionally render map-specific components
 */
const isMapPage = computed(() => {
  return route.name === 'map' || route.path.includes('/map')
})

/**
 * Handler for radio button filter changes (all/free/sale)
 * Updates the filter store with the selected option
 * @param filter The selected radio filter value
 */
const handleRadioFilter = (filter: string) => {
  filterStore.radioFilter = filter
}

/**
 * Handler for address filter changes
 * Updates the filter store with address and range values
 * @param filter Object containing address string and range number
 */
const handleAddressFilter = (filter: { address: string; range: number }) => {
  filterStore.filterAddress = filter
}

/**
 * Handler for price filter changes
 * Updates minimum and maximum price filters in the store
 * @param filter Object containing minPrice and maxPrice values
 */
const handlePriceFilter = (filter: { minPrice: number | null; maxPrice: number | null }) => {
  filterStore.minPriceFilter = filter.minPrice
  filterStore.maxPriceFilter = filter.maxPrice
}

/**
 * Handler for sorting option changes
 * Updates the sort order in the filter store
 * @param sortValue The selected sort order value
 */
const handleSort = (sortValue: string) => {
  filterStore.sortOrder = sortValue
}
</script>

<template>
  <!-- Main container for all filter components -->
  <div class="filter-container">
    <div class="filter-section">
      <!-- Section header -->
      <h3 class="filter-heading">{{t('filter.filterOptions')}}</h3>

      <!-- Address filter with location and range selection -->
      <FilterAddress :addressFilter="filterStore.filterAddress" @filter="handleAddressFilter" />

      <!-- Map preview section - only shown when not on the map page -->
      <div class="filter-map-container" v-if="!isMapPage">
        <h4>Area in map</h4>
        <div class="mini-map-wrapper">
          <MapComponent />
        </div>
        <div class="map-distance">
          <span>Distance</span>
          <span>{{ filterStore.filterAddress.range }} {{t('filter.km')}}</span>
        </div>
      </div>

      <!-- Category dropdown - only shown on the map page -->
      <div v-if="isMapPage">
        <FilterDropdown />
      </div>

      <!-- Radio filter for item type (all/free/sale) -->
      <FilterRadios :selectedFilter="filterStore.radioFilter" @filter="handleRadioFilter" />

      <!-- Price range filter -->
      <PriceFilter
        :minPrice="filterStore.minPriceFilter"
        :maxPrice="filterStore.maxPriceFilter"
        @filter="handlePriceFilter"
      />

      <!-- Sort options at the bottom of filter section -->
      <div class="filter-header">
        <SortingFilter :selectedSort="filterStore.sortOrder" @sort="handleSort" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.filter-heading {
  font-size: 1.2rem;
  font-weight: 600;
  margin-bottom: 1rem;
  color: #374151;
}

.filter-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.filter-container {
  padding: 1.5rem;
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  width: 100%;
  box-sizing: border-box;
}

.filter-map-container {
  margin-top: 0;
}

.mini-map-wrapper {
  height: 400px;
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
  margin: 0.5rem 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.map-distance {
  display: flex;
  justify-content: space-between;
  margin-top: 0.5rem;
  font-size: 0.9rem;
  color: #666;
}

h4 {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  color: #333;
}

@media screen and (max-width: 768px) {
  .filter-container {
    padding: 1rem;
    width: 100%;
    box-sizing: border-box;
  }

  .filter-section {
    gap: 0.75rem;
  }
}
</style>
