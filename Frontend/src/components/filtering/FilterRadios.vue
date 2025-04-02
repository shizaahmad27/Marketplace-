<script setup lang="ts">
const emit = defineEmits<{
  filter: [value: string];
}>();

const filter = (e: Event) => {
  const target = e.target as HTMLInputElement | null;
  if (target) {
    emit("filter", target.value);
  }
};
</script>

<template>
  <label class="filter-label">
    <input type="radio" name="show" value="all" checked @change="filter">
    <span>Show All</span>
  </label>
  <label class="filter-label">
    <input type="radio" name="show" value="today" @change="filter">
    <span>Due Today</span>
  </label>
  <label class="filter-label">
    <input type="radio" name="show" value="past" @change="filter">
    <span>Past Due</span>
  </label>
</template>

<style scoped>
.filter-label {
  display: flex;
  align-items: center;
  margin-right: 1rem;
  cursor: pointer;
}

.filter-label input[type="radio"] {
  margin-right: 0.5rem;
}

.filter-label span {
  white-space: nowrap;
  font-size: 0.875rem;
  color: #333;
}
</style>
