import { defineStore } from 'pinia'
import { ref, onMounted } from 'vue'
import axios from 'axios'

interface Category {
  id: number
  name: string
  slug: string
}

export const useCategoryStore = defineStore('category', () => {
  const categories = ref<Category[]>([
    { id: 1, name: 'Elektronikk', slug: 'elektronikk' },
    { id: 2, name: 'Biler og motor', slug: 'biler-og-motor' },
    { id: 3, name: 'Møbler & interiør', slug: 'mobler-interior' },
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

  //const fetchCategories = async (): Promise<void> => {
    //try {
      // TODO: Endre til riktig API-endepunkt
      //const response = await axios.get<Category[]>('/api/categories')
      //categories.value = response.data
    //} catch (error) {
      //console.error('Feil ved henting av kategorier:', error)
    //}
  //}

  //return {
    //categories,
    //fetchCategories,
  //}
//})
