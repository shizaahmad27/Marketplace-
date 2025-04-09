<script setup>
/**
 * Category.vue
 * Component to display a list of categories.
 * Each category is represented as a button.
 * When clicked, it navigates to the respective category page.
 */
import { onMounted } from 'vue'
import { useCategoryStore } from '@/stores/categoryStore'
import { useRouter } from 'vue-router'
import { useI18n } from "vue-i18n";

const categoryStore = useCategoryStore()
const router = useRouter()
const { t } = useI18n();

/**
 * Fetch category data when component mounts
 * This ensures we have the latest category data from the store
 * before rendering the component
 */
onMounted(() => {
  categoryStore.fetchCategories()
})

/**
 * Navigate to the selected category page
 * @param {string} categorySlug - URL-friendly identifier for the category
 */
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
