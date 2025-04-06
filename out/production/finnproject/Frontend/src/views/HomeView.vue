<script setup lang="ts">
import Searchbar from "@/components/Searchbar.vue";
import Category from "@/components/Category.vue";
import {onMounted} from "vue";
import {useItemStore} from "@/stores/itemStore";
import FilterTable from "@/components/filtering/FilterTable.vue";

const itemStore = useItemStore()

onMounted(() => {
  itemStore.fetchItems()
});
</script>

<template>
  <div>
    <Searchbar />
    <Category />
    <FilterTable />
  </div>
</template>
