<script setup lang="ts">
import Searchbar from "@/components/Searchbar.vue";
import Category from "@/components/Category.vue";
import {onMounted, computed} from "vue";
import {useRouter} from "vue-router";
import {useI18n} from "vue-i18n";
import {useItemStore} from "@/stores/itemStore";
import ItemList from "@/components/ItemList.vue";
import CategoryItemView from "@/views/CategoryItemView.vue";
import MapButton from "@/components/map/MapButton.vue";
import FilterTable from "@/components/filtering/FilterTable.vue";
import { useImageStore } from '@/stores/imageStore.ts'
import { useCategoryStore } from '@/stores/categoryStore.ts'


const itemStore = useItemStore()
const { t } = useI18n();
const router = useRouter();
const imageStore = useImageStore()
const categoryStore = useCategoryStore()

onMounted(() => {
  itemStore.fetchItems()
  imageStore.fetchImages()
  categoryStore.fetchCategories();


});

const goToMapPage = () => {
  router.push({ name: 'map' });
};

const displayItems = computed(() => {
  const items = computed(() => itemStore.items)

  return items.value.map(item => ({
    id: item.id,
    title: item.name,
    price: item.price
  }));
});
</script>

<template>
  <div>
    <div class="header-container">
      <Searchbar />
      <MapButton @click="goToMapPage" />
    </div>
    <div class="layout-table">
      <Category />
      <div class="item-cell">
        <ItemList :items=displayItems />
        <CategoryItemView />
      </div>
    </div>
  </div>
</template>

<style scoped>
.header-container {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.layout-table {
  width: 100%;
  border-collapse: collapse;
}

.item-cell {
  vertical-align: top;
  padding: 1rem;
  width: 70%;
}

@media screen and (max-width: 768px) {
  .layout-table,
  .layout-table tr,
  .layout-table td {
    display: block;
    width: 100%;
  }
}
</style>
