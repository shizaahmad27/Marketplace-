<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useItemsStore } from '@/stores/itemStore'
import ItemList from '@/components/ItemList.vue'

const route = useRoute()
const itemsStore = useItemsStore()
const categorySlug = ref(route.params.slug as string)

onMounted(() => {
  itemsStore.fetchItemsByCategory(categorySlug.value)
})

watch(
    () => route.params.slug,
    (newSlug) => {
      categorySlug.value = newSlug as string
      itemsStore.fetchItemsByCategory(categorySlug.value)
    }
)
</script>

<template>
  <div class="category-item-view">
    <h1>{{ categorySlug }}</h1>

    <div v-if="itemsStore.loading">Laster items...</div>
    <ItemList v-else :items="itemsStore.items" />
  </div>
</template>

<style scoped>
.category-item-view {
  text-align: center;
}
</style>

