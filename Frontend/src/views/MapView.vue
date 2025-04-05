<script setup lang="ts">
import { useRouter } from "vue-router";
import MapComponent from "@/components/map/MapComponent.vue";
import FilterTable from "@/components/filtering/FilterTable.vue";
import SearchForm from "@/components/filtering/SearchForm.vue";

const router = useRouter();
const goBack = () => {
  router.go(-1);
};
</script>

<template>
  <div class="header">
    <SearchForm />
    <button class="back-arrow-btn" @click="goBack">←</button>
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
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-top: 20px;
  padding: 0.75rem 1rem;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.9rem;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.back-arrow-btn:hover {
  background-color: rgba(0, 0, 0, 0.05);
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
