<script setup lang="ts">
import Searchbar from "@/components/Searchbar.vue";
import Category from "@/components/Category.vue";
import {onMounted, computed} from "vue";
import {useRouter} from "vue-router";
import {useI18n} from "vue-i18n";
import {useItemStore} from "@/stores/itemStore";
import ItemList from "@/components/ItemList.vue";

const itemStore = useItemStore()
const { t } = useI18n();
const router = useRouter();

onMounted(() => {
  itemStore.fetchItems()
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
      <button class="map-button" @click="goToMapPage">
        <i class="fas fa-map"></i>
        <span class="button-text">{{t('buttons.map')}}</span>
      </button>
    </div>
    <div class="layout-table">
      <Category />
      <div class="item-cell">
        <ItemList :items=displayItems />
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

.map-button {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0 0.75rem;
  padding: 0.75rem 1rem;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.9rem;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.map-button:hover {
  background-color: rgba(0, 0, 0, 0.05);
}

.map-button.active {
  background-color: rgba(0, 0, 0, 0.08);
  font-weight: 500;
}

.map-button i {
  font-size: 1.25rem;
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
