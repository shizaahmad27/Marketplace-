<script setup lang="ts">
import {computed, onMounted, ref, watch} from 'vue';
import {useRoute} from 'vue-router';
import {useCategoryStore} from '@/stores/categoryStore';
import {useItemStore} from '@/stores/itemStore';
import {useImageStore} from "@/stores/imageStore";
import ItemList from '@/components/ItemList.vue';

const route = useRoute();
const categoryStore = useCategoryStore();
const itemStore = useItemStore();
const imageStore = useImageStore();

const categorySlug = ref(route.params.slug as string);

onMounted(async () => {
  try {
    await categoryStore.fetchCategories();
    await itemStore.fetchItems();
    await imageStore.fetchImages();
  } catch (error) {
    console.error("Error in onMounted:", error);
  }
});

watch(() => route.params.slug, (newSlug) => {
  categorySlug.value = newSlug as string;
});

const category = computed(() => {
  return categoryStore.getCategoryBySlug(categorySlug.value);
});

const displayItems = computed(() => {
  if (!category.value) return [];

  return itemStore.items
    .filter(item => {
      const categoryId = item.categoryId || (item.category && item.category.id);
      return categoryId === category.value.id;
    })
    .map(item => ({
      id: item.id,
      title: item.name || item.title,
      price: item.price
    }));
});
</script>

<template>
  <div class="category-view">
    <h1 v-if="category">{{ category.name }}</h1>
    <h1 v-else>Category not found</h1>

    <p v-if="category">{{ category.description }}</p>

    <div v-if="displayItems.length > 0">
      <ItemList :items="displayItems"/>
    </div>
    <div v-else>
      <p>No items found in this category.</p>
    </div>
  </div>
</template>
