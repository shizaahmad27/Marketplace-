<script setup>
import { onMounted } from 'vue'
import { useCategoryStore } from '@/stores/categoryStore'
import { useRouter } from 'vue-router'

const categoryStore = useCategoryStore()
const router = useRouter()

// Hent kategoriene når komponenten monteres
onMounted(() => {
  categoryStore.fetchCategories()
})

const goToCategory = (categorySlug) => {
  router.push(`/category/${categorySlug}`)
}
</script>

<template>
  <div class="category-list">
    <h2>Kategorier</h2>
    <div class="buttons">
      <button
        v-for="category in categoryStore.categories"
        :key="category.id"
        @click="goToCategory(category.slug)"
        class="category-button"
      >
        {{ category.name }}
      </button>
    </div>
  </div>
</template>

<style scoped>
.category-list {
  text-align: center;
}
.category-list{
  margin-top: 20px;
}

.buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: center;
}

.category-button {
  padding: 10px 20px;
  border: none;
  background-color: #007bff;
  color: white;
  cursor: pointer;
  border-radius: 5px;
  transition: background 0.3s;
}

.category-button:hover {
  background-color: #0056b3;
}
</style>
