import {defineStore} from 'pinia'
import type {Item} from '@/types/types'
import {itemService} from '@/services/item/itemService'
import {bookmarkService} from '@/services/bookmark/bookmarkService'
import { archivedItemService } from '@/services/item/archivedItemService'

export const useItemStore = defineStore('items', {
  state: () => ({
    items: [] as Item[],
    loading: false,
    error: null as Error | null,
  }),

  actions: {
    async fetchItems() {
      this.loading = true;
      try {
        const items = await itemService.getItems();
        this.items = items;
        localStorage.setItem('storedItems', JSON.stringify(items));
        this.error = null;
      } catch (error) {
        this.error = error as Error;
        console.error('Error fetching items:', error);
      } finally {
        this.loading = false;
      }
    },

    // Add method to restore items from localStorage
    restoreItems() {
      const storedItems = localStorage.getItem('storedItems');
      if (storedItems) {
        this.items = JSON.parse(storedItems);
        return true;
      }
      return false;
    },

    async reserveItem(itemId: number): Promise<boolean> {
      console.log('Reserving item with ID:', itemId);
      try {
        const userId = localStorage.getItem('userId');
        const response = await itemService.reserveItem(itemId, userId);
        console.log('Response from reserving item:', response);

        if (response === "Item reserved successfully") {
          const itemIndex = this.items.findIndex(item => item.id === itemId);
          if (itemIndex !== -1) {
            // Update the item status in the store
            this.items[itemIndex] = {
              ...this.items[itemIndex],
              status: 'RESERVED'
            };
            // Update localStorage
            localStorage.setItem('storedItems', JSON.stringify(this.items));
          }
          return true;
        }
        return false;
      } catch (error) {
        console.error('Error reserving item:', error);
        return false;
      }
    },

    getItemById(itemId: number): Item | null {
      if (!Array.isArray(this.items)) {
        console.warn('Items is not an array when searching by ID');
        return null;
      }
      const item = this.items.find(item => item.id === itemId);
      return item || null;
    },

    getItemsByCategory(categoryId: number) {
      if (!Array.isArray(this.items)) {
        console.warn('Items is not an array when filtering by category');
        return [];
      }
      return this.items.filter(item => item.category?.id === categoryId);
    },

    async buyItem(itemId: number): Promise<boolean> {
      console.log('Buying item with ID:', itemId);
      const response = await itemService.buyItem(itemId);
      console.log('Response from buying item:', response);

      if (response === true) {
        const itemIndex = this.items.findIndex(item => item.id === itemId);
        if (itemIndex !== -1) {
          this.items[itemIndex] = {
            ...this.items[itemIndex],
            status: 'sold'
          };
        }
      }
      return response;
    },

    async addItem(newItem: Omit<Item, 'id'>): Promise<any> {
      const response = await itemService.addItem(newItem);
      console.log('Response from adding item:', response);
      return response;
    },
    async deleteItem(itemId: number): Promise<void> {
      const response = await itemService.deleteItem(itemId);
      console.log('Response from deleting item:', response);
    },

    async bookmarkItem(itemId: number): Promise<void> {
      const response = await bookmarkService.bookmarkItem(itemId);
      console.log('Response from bookmarking item:', response);
    },

    async archiveItem(itemId: number): Promise<string> {
      const response = await archivedItemService.archiveItem(itemId);

      if (response) {
        const itemIndex = this.items.findIndex(item => item.id === itemId);
        if (itemIndex !== -1) {
          this.items[itemIndex] = {
            ...this.items[itemIndex],
            status: 'archived'
          };
        }
      }
      return response;
    },

    async unarchiveItem(itemId: number): Promise<string> {
      const response = await archivedItemService.unarchiveItem(itemId);

      if (response) {
        const itemIndex = this.items.findIndex(item => item.id === itemId);
        if (itemIndex !== -1) {
          this.items[itemIndex] = {
            ...this.items[itemIndex],
            status: 'active'
          };
        }
      }
      return response;
    },
  }
})
