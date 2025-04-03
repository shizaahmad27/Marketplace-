<script setup lang="ts">
const emit = defineEmits<{
  search: [value: string];
}>();

const search = (e: Event) => {
  const target = e.target as HTMLInputElement;
  if (target) {
    emit("search", target.value);
  }
};
</script>

<template>
  <form class="py-3 px-4 flex items-center">
    <label for="search-input" class="sr-only">Search</label>
    <div class="relative w-full">
      <input
        id="search-input"
        type="text"
        @input="search"
        placeholder="Search..."
        class="input-field"/>
    </div>
  </form>
</template>

<style scoped>
.input-field {
  background-color: #f9fafb;
  border: 1px solid #d1d5db;
  color: #111827;
  padding: 0.5rem 1rem;
  width: 100%;
  box-sizing: border-box;
  border-radius: 0.375rem;
}

.input-field:focus {
  border-color: #3b82f6;
  outline: none;
}
</style>
