<script setup lang="ts">
import { ref, watch, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useItemsStore } from '@/stores/itemStore'
import { useCategoryStore } from '@/stores/categoryStore'
import ItemList from '@/components/ItemList.vue'

const route = useRoute()
const itemsStore = useItemsStore()
const categoryStore = useCategoryStore()

// Bruk slug fra URL for å finne kategoriens ID
const categorySlug = ref(route.params.slug as string)

// Finn kategori basert på slug
const category = computed(() => {
  return categoryStore.categories.find(cat => cat.slug === categorySlug.value);
});

onMounted(() => {
  // Når komponenten er lastet, hent kategoriens ID og fetch items for den kategorien
  const categoryId = category.value?.id
  if (categoryId) {
    console.log(`fetching items: ${categoryId}`)
    itemsStore.fetchItemsByCategory(categoryId)
  }
})

watch(
    () => route.params.slug,
    (newSlug) => {
      categorySlug.value = newSlug as string;
      const categoryId = category.value?.id;
      if (categoryId) {
        console.log(`fetching items: ${categoryId}`)
        itemsStore.fetchItemsByCategory(categoryId); // Kall på riktig kategoriId
      }
    }
);
</script>

<template>
  <div class="category-item-view">
    <!-- Bruk kategoriens navn som overskrift -->
    <h1>{{ category?.name || 'Category not found' }}</h1>

    <div v-if="itemsStore.loading">Loading items...</div>
    <ItemList v-else :items="itemsStore.items.filter(item => item.categoryId === category?.id)" />
  </div>
</template>

<style scoped>
.category-item-view {
  text-align: center;
}
</style>
