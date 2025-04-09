<script setup lang="ts">
/**
 * MapView.vue
 * Component to display a map view with a filter table and search functionality.
 */
import { useRouter } from "vue-router";
import MapComponent from "@/components/map/MapComponent.vue";
import FilterTable from "@/components/filtering/FilterTable.vue";
import SearchForm from "@/components/filtering/SearchForm.vue";
import { useFilterStore } from '@/stores/filterStore';

const router = useRouter();
const filterStore = useFilterStore();

// Navigate to previous page
const goBack = () => {
  router.go(-1);
};

// Update search filter in the store when search is performed
const handleSearch = (searchText: string) => {
  filterStore.searchFilter = searchText;
};
</script>

<template>
  <!-- Template structure with header, filter panel and map component -->
  <div class="header">
    <SearchForm @search="handleSearch"/>
    <button class="style-button back-arrow-btn" @click="goBack">←</button>
  </div>
  <div class="map-view-container">
    <div class="left-panel">
      <FilterTable />
    </div>
    <div class="map-container">
      <MapComponent />
    </div>
  </div>
</template>

<style scoped>
.header {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1rem;
}

.back-arrow-btn {
  margin-top: 20px;
  transition: background-color 0.2s, box-shadow 0.2s;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.back-arrow-btn:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
}

.map-view-container {
  display: flex;
  height: calc(100vh - 100px);
  width: 100%;
  padding: 0;
  margin: 20px 0 0 0;
  max-width: 100%;
  position: relative;
  left: 0;
}

.left-panel {
  flex: 0 0 280px;
  height: 100%;
  padding: 0;
  margin: 0 16px 0 0;
  box-sizing: border-box;
  overflow-y: auto;
}
.map-container {
  flex: 1;
  height: 100%;
  padding: 0;
  margin: 0;
}

@media screen and (max-width: 768px) {
  .map-view-container {
    flex-direction: column;
    height: auto;
    margin: 10px 0 0 0;
  }

  .left-panel {
    flex: none;
    width: 100%;
    margin: 0 0 10px 0;
    padding: 0 10px;
    max-height: 40vh;
    overflow-y: auto;
  }

  .map-container {
    height: 50vh;
    width: 100%;
  }
}
</style>
