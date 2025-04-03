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
  width: 100%;
  padding: 0.75rem 1rem;
  font-size: 1rem;
  border: 2px solid #d1d5db;
  border-radius: 8px;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
}

.input-field:focus {
  border-color: #3b82f6;
  outline: none;
  box-shadow: 0 0 5px rgba(59, 130, 246, 0.5);
}
</style>
