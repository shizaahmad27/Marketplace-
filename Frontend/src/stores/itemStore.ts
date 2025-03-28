import { defineStore } from 'pinia'
import { ref } from 'vue'

interface Item {
  id: number
  title: string
  description: string
  price: number
  categoryId: number
  imageUrl: string
}

export const useItemsStore = defineStore('items', () => {
  const items = ref<Item[]>([])
  const loading = ref(false)

  const testItems: Item[] = [
    {
      id: 1,
      title: 'iPhone 14 Pro',
      description: 'Ny iPhone med fantastisk kamera',
      price: 12999,
      categoryId: 1,
      imageUrl: '',
    },
    {
      id: 2,
      title: 'Ipad Air 5',
      description: 'Lettvekts iPad med M1-chip',
      price: 7999,
      categoryId: 1,
      imageUrl: '',
    },
    {
      id: 3,
      title: 'Gaming PC',
      description: 'Kraftig gaming PC med RTX 4080',
      price: 19999,
      categoryId: 1,
      imageUrl: '',
    }
  ]

  const fetchItems = async (): Promise<void> => {
    loading.value = true
    console.log('Simulerer API-kall for items...')

    // Simulerer forsinkelse før dataen blir lastet
    setTimeout(() => {
      items.value = testItems // Setter testdata som om det var hentet fra et API
      loading.value = false
      console.log('Items lastet:', items.value)
    }, 1000) // Forsinkelse på 1 sekund
  }

  // Hent items basert på kategori (bruker slug)
  const fetchItemsByCategory = async (categorySlug: string): Promise<void> => {
    loading.value = true
    console.log(`Simulerer API-kall for items med kategori: ${categorySlug}...`)

    setTimeout(() => {
      items.value = testItems.filter(item => item.category_slug === categorySlug)
      loading.value = false
      console.log(`Items for kategori '${categorySlug}' lastet:`, items.value)
    }, 1000) // Forsinkelse på 1 sekund
  }

  return {
    items,
    loading,
    fetchItems,
    fetchItemsByCategory
  }
})
