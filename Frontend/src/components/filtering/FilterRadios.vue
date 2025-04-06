<script setup lang="ts">
import { ref, onMounted } from 'vue';

const props = defineProps<{
  selectedFilter?: string;
}>();

const selectedValue = ref('all');

onMounted(() => {
  if (props.selectedFilter) {
    selectedValue.value = props.selectedFilter;
  }
});

const emit = defineEmits<{
  (event: "filter", value: string): void;
}>();

const filter = (e: Event) => {
  const target = e.target as HTMLInputElement | null;
  if (target) {
    selectedValue.value = target.value;
    emit("filter", target.value);
  }
};
</script>

<template>
  <div class="radio-filters">
    <label class="filter-label">
      <input
        type="radio"
        name="show"
        value="all"
        :checked="selectedValue === 'all'"
        @change="filter">
      <span>Show All</span>
    </label>
    <label class="filter-label">
      <input
        type="radio"
        name="show"
        value="free"
        :checked="selectedValue === 'free'"
        @change="filter">
      <span>For Free</span>
    </label>
    <label class="filter-label">
      <input
        type="radio"
        name="show"
        value="sale"
        :checked="selectedValue === 'sale'"
        @change="filter">
      <span>For Sale</span>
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

.filter-label input[type="radio"] {
  margin-right: 0.5rem;
}
</style>
