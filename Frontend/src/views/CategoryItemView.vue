<script setup lang="ts">
import { ref, watch, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useItemStore } from '@/stores/itemStore'
import { useCategoryStore } from '@/stores/categoryStore'
import ItemList from '@/components/ItemList.vue'

const route = useRoute()
const itemsStore = useItemStore()
const categoryStore = useCategoryStore()

const categorySlug = ref(route.params.slug as string)

const category = computed(() => {
  return categoryStore.categories.find(cat => cat.slug === categorySlug.value);
});

// Filter items based on category
const filteredItems = computed(() => {
  return itemsStore.items.filter(item => item.categoryId === category.value?.id);
});

// Transform items to match expected type
const transformedItems = computed(() => {
  return filteredItems.value
  .filter((item) => item.id !== undefined && item.imageUrl !== undefined)
  .map(({ id, title, imageUrl }) => ({ id, title, imageUrl }));
});

onMounted(async () => {
  await itemsStore.fetchItems();
});

watch(
  () => category.value?.id,
  async (categoryId) => {
    if (categoryId) {
      console.log(`Fetching items: ${categoryId}`);
      await itemsStore.fetchItems();
    }
  },
  { immediate: true }
);
</script>

<template>
  <div class="category-item-view">
    <h1>{{ category?.name || 'Category not found' }}</h1>
    <ItemList :items="filteredItems.map(({ id = 0, title, imageUrl = '' }) => ({ id, title, imageUrl }))" />
  </div>
</template>

<style scoped>
.category-item-view {
  text-align: center;
}
</style>
