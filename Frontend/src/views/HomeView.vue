<script setup lang="ts">
import Searchbar from "@/components/Searchbar.vue";
import Category from "@/components/Category.vue";
import {onMounted} from "vue";
import {useItemStore} from "@/stores/itemStore";
import FilterTable from "@/components/filtering/FilterTable.vue";
import { useImageStore } from '@/stores/imageStore.ts'
import { useCategoryStore } from '@/stores/categoryStore.ts'

const itemStore = useItemStore()
const imageStore = useImageStore()
const categoryStore = useCategoryStore()

onMounted(() => {
  itemStore.fetchItems()
  imageStore.fetchImages()
  categoryStore.fetchCategories();


});
</script>

<template>
  <div>
    <Searchbar />
    <Category />
    <FilterTable />
  </div>
</template>
