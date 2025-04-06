<script setup lang="ts">
import { computed, ref } from "vue";

const show = ref(false);

const props = defineProps<{ items: { category: { name: string } }[] }>();
const emit = defineEmits<{
  (event: "filter", filter: string[]): void;
}>();

const selectedCategories = ref<string[]>([]);

const categories = computed(() => {
  return Array.from(new Set(props.items.map(item => item.category.name)));
});

const filter = (e: Event) => {
  const target = e.target as HTMLInputElement;
  const category = target.value;

  if (target.checked) {
    selectedCategories.value.push(category);
  } else {
    selectedCategories.value = selectedCategories.value.filter(c => c !== category);
  }
  emit("filter", [...selectedCategories.value]);
};

</script>

<template>
  <div class="filter-container">
    <button @click="show = !show" class="filter-button">
      Filter by Category
    </button>
    <div v-if="show" class="filter-dropdown">
      <h6 class="filter-title">Categories</h6>
      <ul class="filter-list">
        <li v-for="category in categories" :key="category">
          <input
            @change="filter"
            type="checkbox"
            :value="category"
            class="filter-checkbox"
          />
          <label
            :for="`filter_option`"
            class="filter-label">
            {{ category }}
          </label>
        </li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.filter-container {
  position: relative;
  width: 100%;
}

.filter-button {
  width: 100%;
  padding: 0.75rem 1rem;
  font-size: 1rem;
  background-color: #3b82f6;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.filter-dropdown {
  position: absolute;
  top: 110%;
  right: 0;
  z-index: 10;
  width: 200px;
  padding: 0.75rem;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.filter-title {
  margin-bottom: 0.5rem;
  font-size: 1rem;
  font-weight: bold;
  color: #1f2937;
}

.filter-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.filter-list li {
  display: flex;
  align-items: center;
  margin-bottom: 0.5rem;
}

.filter-checkbox {
  width: 16px;
  height: 16px;
  margin-right: 0.5rem;
}

.filter-label {
  font-size: 0.9rem;
  color: #374151;
}
</style>
