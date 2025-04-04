<script setup lang="ts">
import { useRouter } from "vue-router";
import MapComponent from "@/components/map/MapComponent.vue";
import FilterTable from "@/components/filtering/FilterTable.vue";

const router = useRouter();
const goToHomePage = () => {
  router.push('/home');
};
</script>

<template>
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
.map-view-container {
  display: flex;
  gap: 1rem;
  align-items: flex-start;
  padding: 0.5rem;
  height: 100%;
  width: 100%;
}
.left-panel {
  flex: 0 0 10%;
  display: flex;
  flex-direction: column;
}

.map-container {
  flex: 1;
  height: 100%;
}
</style>
