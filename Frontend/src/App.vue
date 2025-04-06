<script setup lang="ts">
import { RouterView, useRouter } from 'vue-router'
import Navbar from "@/components/Navbar.vue";
import LanguageSelector from './components/LanguageSelector.vue'
import { useItemStore } from "@/stores/itemStore.ts";
import { useImageStore } from "@/stores/imageStore.ts";
import { useCategoryStore } from "@/stores/categoryStore.ts";
import { useI18n } from "vue-i18n";
import { onMounted } from "vue";

const itemStore = useItemStore()
const imageStore = useImageStore()
const categoryStore = useCategoryStore()

const { t } = useI18n();
const router = useRouter();

onMounted(async () => {
  const itemsRestored = itemStore.restoreItems();
  const restoredFromStorage = itemStore.restoreBookmarks();

  await itemStore.fetchUserBookmarks();

  if (!itemsRestored || itemStore.items.length === 0) {
    await itemStore.fetchItems();
  } else {
    console.log('Items restored from localStorage');
  }

  await  imageStore.fetchImages();
  await categoryStore.fetchCategories();
});
</script>

<template>
  <div id="app">
    <Navbar />
    <div class="content-wrapper">
      <!-- Router view or other content goes here -->
      <RouterView />
    </div>
  </div>
</template>

<style>
@media (min-width: 1024px) {
  header {
    display: flex;
    place-items: center;
    padding-right: 1rem;
  }
  .content-wrapper {
    max-width: 1280px;
    margin: 0 auto;
    padding: 5rem;
  }
  #app {
    position: relative;
  }
}
</style>
