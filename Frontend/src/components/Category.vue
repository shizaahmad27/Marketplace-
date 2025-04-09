<script setup>
import { onMounted } from 'vue'
import { useCategoryStore } from '@/stores/categoryStore'
import { useRouter } from 'vue-router'
import { useI18n } from "vue-i18n";

const categoryStore = useCategoryStore()
const router = useRouter()
const { t } = useI18n();

onMounted(() => {
  categoryStore.fetchCategories()
})

const goToCategory = (categorySlug) => {
  router.push(`/category/${categorySlug}`)
}
</script>

<template>
  <div class="category-list">
    <div class="buttons">
      <button
        v-for="category in categoryStore.categories"
        :key="category.id"
        @click="goToCategory(category.slug)"
        class="style-button category-button"
      >
        <span v-if="category.icon" class="material-icons category-icon">{{ category.icon }}</span>
        {{ t(category.name) }}
      </button>
    </div>
  </div>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/icon?family=Material+Icons');

.category-list {
  text-align: center;
  margin-top: 20px;
}

.buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.category-button {
  color: white;
  background-color: #3498db;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
}

.category-button:hover {
  background-color: #7fc3f1;
  color: black;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
}

.category-button.active {
  background-color: #3A6EA5;
  font-weight: 500;
}

.category-button i {
  font-size: 1.25rem;
}
</style>
