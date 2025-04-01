import { defineStore } from 'pinia'
  import { ref, onMounted } from 'vue'
  import type { Category } from "@/types/types"
  import { categoryService } from "@/services/category/categoryService"

  export const useCategoryStore = defineStore('category', () => {
    const categories = ref<Category[]>([])

    // Generate slug from category name
    const generateSlug = (name: string): string => {
      return name.toLowerCase().replace(/\s+/g, '-');
    }

  // In your stores, add proper error handling
  const fetchCategories = async (): Promise<void> => {
    try {
      const fetchedCategories = await categoryService.getCategories();

      // Add slug property to each category
      categories.value = fetchedCategories.map(category => ({
        ...category,
        slug: category.slug || generateSlug(category.name)
      }));

      console.log("Categories with slugs:", categories.value);
    } catch (error) {
      console.error("Failed to fetch categories:", error);
      throw error; // Re-throw to handle in component
    }
  }

   // In categoryStore.ts
const getCategoryBySlug = (slug: string): Category | undefined => {
  console.log("Looking for slug:", slug);
  console.log("Available slugs:", categories.value.map(c => c.slug));

  // Handle "undefined" string case
  if (slug === "undefined") return undefined;

  return categories.value.find(cat => cat.slug === slug);
}
    onMounted(() => {
      fetchCategories()
    })

    return {
      categories,
      fetchCategories,
      getCategoryBySlug
    }
  })
