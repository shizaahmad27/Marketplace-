<script setup lang="ts">
import Searchbar from "@/components/Searchbar.vue";
import Category from "@/components/Category.vue";
import {onMounted} from "vue";
import {useItemStore} from "@/stores/itemStore";
import ItemTable from "@/components/filtering/ItemTable.vue";

const itemStore = useItemStore()

onMounted(() => {
  itemStore.fetchItems()
});
</script>

<template>
  <div>
    <Searchbar />
    <Category />
    <ItemTable />
  </div>
</template>
