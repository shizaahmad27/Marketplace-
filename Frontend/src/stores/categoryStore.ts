import { defineStore } from 'pinia'
import { ref, onMounted } from 'vue'
import type { Category } from "@/types/types"
import { categoryService } from "@/services/category/categoryService" // You need to create this service

export const useCategoryStore = defineStore('category', () => {
  const categories = ref<Category[]>([])

  // Fetch categories from the API
  const fetchCategories = async (): Promise<void> => {
    try {
      categories.value = await categoryService.getCategories()
    } catch (error) {
      console.error("Failed to fetch categories:", error)
    }
  }

  onMounted(() => {
    fetchCategories()
  })

  return {
    categories,
    fetchCategories,
  }
})
