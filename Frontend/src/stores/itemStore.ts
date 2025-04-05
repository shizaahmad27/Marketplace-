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
      if (!Array.isArray(this.items)) {
        console.warn('Items is not an array when filtering by category');
        return [];
      }
      return this.items.filter(item => item.category?.id === categoryId);
    },

    getItemById(itemId: number): Item | null {
      if (!Array.isArray(this.items)) {
        console.warn('Items is not an array when searching by ID');
        return null;
      }
      // Find the item by its ID
      const item = this.items.find(item => item.id === itemId);
      return item || null;
    },

    async addItem(newItem: Omit<Item, 'id'>): Promise<any> {
      const response = await itemService.addItem(newItem);
      console.log('Response from adding item:', response);
      return response;
    },

    getFullItemsByIds(ids: number[]) {
      if (!Array.isArray(this.items)) {
        console.warn('Items is not an array when filtering by IDs');
        return [];
      }
      return this.items.filter(item => ids.includes(item.id));
    }
  }
})
