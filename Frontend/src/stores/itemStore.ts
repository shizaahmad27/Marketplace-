import {defineStore} from 'pinia'
import type {Item} from '@/types/types'
import {itemService} from '@/services/item/itemService'

export const useItemStore = defineStore('items', {
  state: () => ({
    items: [] as Item[],
  }),
  actions: {
    async fetchItems() {
      this.items = await itemService.getItems()
    },

    getItemsByCategory(categoryId: number) {
      return this.items.filter(item => item.categoryId === categoryId)
    },

    async addItem(newItem: Omit<Item, 'id'>) {
      const response = itemService.addItem(newItem)
      this.items.push(await response)
    }
  }
  // const items = ref<Item[]>([])
  // const loading = ref(false)
  //
  // const testItems: Item[] = [
  //   {
  //     id: 1,
  //     title: 'iPhone 14 Pro',
  //     description: 'Ny iPhone med fantastisk kamera',
  //     price: 12999,
  //     categoryId: 1,
  //     imageUrl: '',
  //   },
  //   {
  //     id: 2,
  //     title: 'Ipad Air 5',
  //     description: 'Lettvekts iPad med M1-chip',
  //     price: 7999,
  //     categoryId: 1,
  //     imageUrl: '',
  //   },
  //   {
  //     id: 3,
  //     title: 'Gaming PC',
  //     description: 'Kraftig gaming PC med RTX 4080',
  //     price: 19999,
  //     categoryId: 1,
  //     imageUrl: '',
  //   }
  // ]
  //
  // const fetchItems = async (): Promise<void> => {
  //   loading.value = true
  //   console.log('Simulerer API-kall for items...')
  //
  //   setTimeout(() => {
  //     items.value = testItems
  //     loading.value = false
  //     console.log('Items lastet:', items.value)
  //   }, 1000)
  // }
  //
  // const fetchItemsByCategory = async (categoryId: number): Promise<void> => {
  //   loading.value = true;
  //   console.log(`Simulerer API-kall for items med kategoriId: ${categoryId}...`);
  //
  //   setTimeout(() => {
  //     items.value = testItems.filter(item => item.categoryId === categoryId); // Sørg for at du filtrerer på categoryId
  //     loading.value = false;
  //     console.log(`Items for kategoriId '${categoryId}' lastet:`, items.value);
  //   }, 1000);
  // };
  //
  // const addItem = (newItem: Omit<Item, 'id'>) => {
  //   const id = items.value.length > 0 ? items.value[items.value.length - 1].id + 1 : 1
  //   const itemToAdd = { id, ...newItem }
  //   items.value.push(itemToAdd)
  //   console.log('Nytt item lagt til:', itemToAdd)
  // }
  //
  // return {
  //   items,
  //   loading,
  //   fetchItems,
  //   fetchItemsByCategory,
  //   addItem
  // }
})
