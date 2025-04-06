import { defineStore } from 'pinia'
import { ref, onMounted } from 'vue'
import type { Category } from "@/types/types"
import { categoryService } from "@/services/category/categoryService"
import {Item} from "@/types/types";
import {itemService} from "@/services/item/itemService";

  export const useCategoryStore = defineStore('category', () => {
    const categories = ref<Category[]>([])
    const loading = ref<boolean>(false)
    const error = ref<string | null>(null)

    // Generate slug from category name
    const generateSlug = (name: string): string => {
      return name.toLowerCase().replace(/\s+/g, '-');
    }

  // In your stores, add proper error handling
    const fetchCategories = async (): Promise<void> => {
      try {
        const fetchedCategories = await categoryService.getCategories();

      // Add slug property to each category
        categories.value = fetchedCategories.map((category: Category) => ({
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

    const addCategory = async (newCategory: Omit<Category, 'id'>): Promise<Category> => {
      loading.value = true;
      error.value = null;

      try {
        // Check if category with same name already exists
        const existingCategory = categories.value.find(
            cat => cat.name.toLowerCase() === newCategory.name.toLowerCase()
        );

        if (existingCategory) {
          throw new Error(`Category "${newCategory.name}" already exists`);
        }

        // Generate slug if not present
        const categoryWithSlug = {
          ...newCategory,
          slug: newCategory.slug || generateSlug(newCategory.name),
        };

        // Save to backend
        const savedCategory = await categoryService.addCategory(categoryWithSlug);

        // Update the categories list in the store
        categories.value.push(savedCategory);

        console.log("Category added:", savedCategory);
        return savedCategory;
      } catch (err) {
        const errorMessage = err instanceof Error ? err.message : 'Unknown error occurred';
        console.error("Failed to add category:", err);
        error.value = `Failed to add category: ${errorMessage}`;
        throw err;
      } finally {
        loading.value = false;
      }
    }

    const deleteCategory = async (categoryId: number): Promise<void> => {
      loading.value = true;
      error.value = null;

      try {
        // Call the delete method from the service
        await categoryService.deleteCategory(categoryId.toString());

        // Remove from local store
        categories.value = categories.value.filter(cat => cat.id !== categoryId);
      } catch (err) {
        const errorMessage = err instanceof Error ? err.message : 'Unknown error occurred';
        console.error("Failed to delete category:", err);
        error.value = `Failed to delete category: ${errorMessage}`;
        throw err;
      } finally {
        loading.value = false;
      }

    }

    onMounted(() => {
      fetchCategories()
    })

    return {
      categories,
      fetchCategories,
      getCategoryBySlug,
      addCategory,
      deleteCategory,
    }
  })
