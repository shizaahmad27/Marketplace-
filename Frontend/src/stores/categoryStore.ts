import { defineStore } from 'pinia'
import { ref, onMounted } from 'vue'
import type {Category} from "@/types/types";

export const useCategoryStore = defineStore('category', () => {
  const categories = ref<Category[]>([
    { id: 1, name: 'Mobiltelefon', slug: 'mobiltelefoner' },
    { id: 2, name: 'Datamaskiner', slug: 'datamaskiner' },
    { id: 3, name: 'Spillkonsoller', slug: 'spillkonsoller' },
    { id: 4, name: 'Sport og friluft', slug: 'sport-friluft' }
  ])

  // Simulerer API-kall
  const fetchCategories = async (): Promise<void> => {
    console.log('Testdata lastet inn:', categories.value)

  }

  onMounted(() => {
    fetchCategories()
  })

  return {
    categories,
    fetchCategories,
  }
})
