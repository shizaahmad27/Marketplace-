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
