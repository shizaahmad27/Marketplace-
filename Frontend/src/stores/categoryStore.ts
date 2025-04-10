import { defineStore } from 'pinia'
import { ref, onMounted, watch } from 'vue'
import type { Category } from "@/types/types"
import { categoryService } from "@/services/category/categoryService"
import { translateText } from '@/services/translation/translationService'
import { useI18n } from 'vue-i18n'
/**
 * Store to manage categories.
 * This store handles fetching, adding, deleting categories, and generating slugs for categories.
 */
export const useCategoryStore = defineStore('category', () => {
  // Types for reactive state variables
  const categories = ref<Category[]>([])
  const loading = ref<boolean>(false)
  const error = ref<string | null>(null)
  const translatedCategories = ref({})
  const { t, locale } = useI18n();

  /**
   * Generates a URL-friendly slug from a category name.
   * @param name - The name of the category.
   * @returns Slug - The generated slug corresponding to the category name.
   */
  const generateSlug = (name: string): string => {
    return name.toLowerCase().replace(/\s+/g, '-')
  }

  /**
   * Fetches the categories from the backend and adds slugs to them.
   * Updates the categories store with fetched categories.
   * @returns Promise<Category[]> A promise that resolves with the fetched categories.
   * @throws Error If fetching categories fails.
   */
  const fetchCategories = async (): Promise<Category[]> => {
    try {
      const fetchedCategories = await categoryService.getCategories()

      // Add slug property to each category
      categories.value = fetchedCategories.map((category: Category) => ({
        ...category,
        slug: category.slug ?? generateSlug(category.name),
        icon: category.iconName ?? null,
      }))

      console.log("Categories with slugs:", categories.value);
      return categories.value;
    } catch (error) {
      console.error("Failed to fetch categories:", error);
      throw error;
    }
  }

  /**
   * Retrieves a category by its slug.
   * @param slug - The slug of the category to fetch.
   * @returns Void Fetches the categories corresponding to the slug, or undefined if not found.
   */
  const getCategoryBySlug = (slug: string): Category | undefined => {
    console.log("Looking for slug:", slug)
    console.log("Available slugs:", categories.value.map(c => c.slug))

    // Handle "undefined" string case
    if (slug === "undefined") return undefined

    return categories.value.find(cat => cat.slug === slug)
  }

  /**
   * Send the newly added category to the backend, and adds to store.
   * @param newCategory - The new category to be added, excluding the 'id' field.
   * @returns Promise<Category> A promise that resolves with the added category.
   * @throws Error If a category with the same name already exists, or if adding the category fails.
   */
  const addCategory = async (newCategory: Omit<Category, 'id'>): Promise<number> => {
    loading.value = true
    error.value = null

    try {
      // Check if category with same name already exists
      const existingCategory = categories.value.find(
        (cat) => cat.name.toLowerCase() === newCategory.name.toLowerCase()
      )

      if (existingCategory) {
        throw new Error(`Category "${newCategory.name}" already exists`)
      }

      // Generate slug if not present
      const categoryWithSlug = {
        ...newCategory,
        slug: newCategory.slug ?? generateSlug(newCategory.name),
        iconName: newCategory.iconName ?? null,
      }

      // Save to backend
      const savedCategory = await categoryService.addCategory(categoryWithSlug)

      // Update the categories list in the store
      categories.value.push(savedCategory)

      console.log("Category added:", savedCategory)
      return savedCategory.id
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Unknown error occurred'
      console.error("Failed to add category:", err)
      error.value = `Failed to add category: ${errorMessage}`
      throw err
    } finally {
      loading.value = false
    }
  }

  /**
   * Deletes a category by its ID.
   * @param categoryId - The ID of the category to be deleted.
   * @returns Promise<void> A promise that resolves when the category is deleted.
   * @throws Error If deleting the category fails.
   */
  const deleteCategory = async (categoryId: number): Promise<void> => {
    loading.value = true
    error.value = null

    try {
      // Call the delete method from the service
      await categoryService.deleteCategory(categoryId)

      // Remove from local store
      categories.value = categories.value.filter((cat) => cat.id !== categoryId)
    } catch (err) {
      const errorMessage = err instanceof Error ? err.message : 'Unknown error occurred'
      console.error("Failed to delete category:", err)
      error.value = `Failed to delete category: ${errorMessage}`
      throw err
    } finally {
      loading.value = false
    }
  }

  // Lifecycle hook to fetch categories when the store is mounted.
  onMounted(() => {
    fetchCategories()
  })

  return {
    categories,
    loading,
    error,
    fetchCategories,
    getCategoryBySlug,
    addCategory,
    deleteCategory,
  }
})
