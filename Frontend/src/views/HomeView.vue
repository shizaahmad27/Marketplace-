<script setup lang="ts">
import Category from "@/components/Category.vue";
import {onMounted, computed, ref, watch} from "vue";
import {useRouter} from "vue-router";
import {useI18n} from "vue-i18n";
import {useItemStore} from "@/stores/itemStore";
import ItemList from "@/components/ItemList.vue";
import MapButton from "@/components/map/MapButton.vue";
import { useImageStore } from '@/stores/imageStore.ts'
import { useCategoryStore } from '@/stores/categoryStore.ts'
import SearchForm from "@/components/filtering/SearchForm.vue";
import { useFilterStore } from '@/stores/filterStore.ts'
import { useUserStore } from '@/stores/userStore.ts'
import { Item } from '@/types/types.ts'
import { useSearchStore } from '@/stores/searchStore.ts'

const itemStore = useItemStore()
const { t } = useI18n();
const router = useRouter();
const imageStore = useImageStore()
const categoryStore = useCategoryStore()
const filterStore = useFilterStore()
const userStore = useUserStore();
const searchStore = useSearchStore()

const recommendedItems = ref<Item[]>([]);


onMounted(() => {
  Promise.all([
    userStore.fetchUserData(),
    itemStore.fetchItems(),
    imageStore.fetchImages(),
    categoryStore.fetchCategories()
  ]).then(() => {loadRecommendedItems()})
});

const goToMapPage = () => {
  router.push({ name: 'map' });
};

const loadRecommendedItems = async () => {
  console.log("getting recommendations for user", userStore.user?.firstname)
  if(userStore.$id) {
    recommendedItems.value = await searchStore.getRecommendedItems(userStore?.user?.id || 0);
  }
};
</script>

<template>
  <div>
    <div class="header-container">
      <SearchForm />
      <MapButton @click="goToMapPage" />
    </div>
    <div class="layout-table">
      <Category />
      <div class="item-cell">
        <h1>Recommended posts</h1>
        <ItemList
          :items="recommendedItems"
          :defaultItemsPerPage="10"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.header-container {
  display: flex;
  align-items: center;
  gap: 1rem;
  justify-content: center;
}

.layout-table {
  width: 100%;
  border-collapse: collapse;
}

.item-cell {
  vertical-align: top;
  padding: 1rem;
  width: 100%;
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
