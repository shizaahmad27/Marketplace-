import {defineStore} from 'pinia'
import type {Item} from '@/types/types'
import {itemService} from '@/services/item/itemService'
import {bookmarkService} from '@/services/bookmark/bookmarkService'
import { archivedItemService } from '@/services/item/archivedItemService'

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
      const item = this.items.find(item => item.id === itemId);
      return item || null;
    },

    async fetchItemById(itemId: number): Promise<void> {
      try {
        const updatedItem = await itemService.getItemById(itemId);
        const index = this.items.findIndex(item => item.id === itemId);

        if (index !== -1) {
          // Replace the existing item with the updated item
          this.items[index] = updatedItem;
        } else {
          // If the item doesn't exist in the store, add it
          this.items.push(updatedItem);
        }
      } catch (error) {
        console.error('Error fetching item by ID:', error);
      }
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

    getFullItemByIds(ids: number[]) {
      if (!Array.isArray(this.items)) {
        console.warn('Items is not an array when searching by IDs');
        return [];
      }
      return this.items.filter(item => ids.includes(item.id));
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

  async reserveItem(itemId: number): Promise<boolean> {
    console.log('VNEKJNSKJNE item with ID:', itemId);
    try {
      const response = await itemService.reserveItem(itemId);
      console.log('Response from reserving item:', response);

      // Assuming the service was successful if no errors were thrown
      const itemIndex = this.items.findIndex(item => item.id === itemId);
      if (itemIndex !== -1) {
        this.items[itemIndex] = {
          ...this.items[itemIndex],
          status: 'reserved'
        };
      }
      return true;
    } catch (error) {
      console.error('Error reserving item:', error);
      return false;
    }
  }
  }
})
