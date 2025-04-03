<script setup lang="ts">
import { computed, ref } from "vue";

const props = defineProps<{ items: { location: string }[] }>();
const emit = defineEmits<{
  (event: "filter", filter: string[]): void;
}>();

const show = ref(false);
const selectedLocations = ref<string[]>([]);

const locations = computed(() => {
  return Array.from(new Set(props.items.map(item => item.location)));
});

const filter = (e: Event) => {
  const target = e.target as HTMLInputElement;
  const location = target.value;
  if (target.checked) {
    selectedLocations.value.push(location);
  } else {
    selectedLocations.value = selectedLocations.value.filter(loc => loc !== location);
  }
  emit("filter", [...selectedLocations.value]);
};
</script>

<template>
  <div class="filter-container">
    <button @click="show = !show" class="filter-button">
      Filter by Location
    </button>
    <div v-if="show" class="filter-dropdown">
      <h6 class="filter-title">Locations</h6>
      <ul class="filter-list">
        <li v-for="location in locations" :key="location">
          <input
            @change="filter"
            type="checkbox"
            :value="location"
            class="filter-checkbox"
          />
          <label class="filter-label">
            {{ location }}
          </label>
        </li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.filter-container {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
  padding: 1rem;
}
.filter-button {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0.5rem 1rem;
  font-size: 0.875rem;
  font-weight: 500;
  color: #1f2937;
}
.filter-dropdown {
  position: absolute;
  top: 3rem;
  right: 0;
  z-index: 10;
  width: 12rem;
  padding: 0.75rem;
  background-color: white;
  border-radius: 0.5rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}
.filter-title {
  margin-bottom: 0.75rem;
  font-size: 0.875rem;
  font-weight: 500;
  color: #1f2937;
}
.filter-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  font-size: 0.875rem;
}
.filter-checkbox {
  width: 1rem;
  height: 1rem;
  background-color: #f3f4f6;
  border: 1px solid #d1d5db;
  border-radius: 0.25rem;
  color: #4b5563;
}
.filter-label {
  margin-left: 0.5rem;
  font-size: 0.875rem;
  font-weight: 500;
  color: #1f2937;
}
</style>
