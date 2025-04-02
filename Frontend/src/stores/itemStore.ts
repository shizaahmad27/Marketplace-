import { defineStore } from 'pinia'
import type { Item } from '@/types/types'
import { itemService } from '@/services/item/itemService'

export const useItemStore = defineStore('items', {
  state: () => ({
    items: [] as Item[],
  }),
  actions: {
    async fetchItems() {
      this.items = await itemService.getItems()
    },

   getItemsByCategory(categoryId: number) {
      if (!Array.isArray(this.items)) {
        console.warn('Items is not an array when filtering by category');
        return [];
      }
      return this.items.filter(item => item.category?.id === categoryId);
    },

    async addItem(newItem: Omit<Item, 'id'>): Promise<Item> {
      try {
        const addedItem = await itemService.addItem(newItem);
        if (addedItem) {
          this.items.push(addedItem);
        }
        return addedItem;
      } catch (error) {
        console.error("Error adding item:", error);
        throw error;
      }
    }
  }
})
