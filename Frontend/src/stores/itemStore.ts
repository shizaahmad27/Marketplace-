import {defineStore} from 'pinia'
import type {Item} from '@/types/types'
import {itemService} from '@/services/item/itemService'
import {bookmarkService} from '@/services/bookmark/bookmarkService'
import { archivedItemService } from '@/services/item/archivedItemService'
import {reservedItemService} from '@/services/item/reservedItemService'
import {useRouter} from "vue-router";

const router = useRouter()

// In your itemStore.ts, add this function

export const useItemStore = defineStore('items', {
  state: () => ({
    items: [] as Item[],
    bookmarkedItems: [] as number[],
    loading: false,
    error: null as Error | null,
  }),

  actions: {
async fetchItems(page = 1, pageSize = 20) {
  this.loading = true;

  try {
  //   // Update itemService to support pagination
    const items = await itemService.getAvailableItems();
    this.items = items;
  //   // Only store current page in localStorage
    try {
      localStorage.setItem('storedItems', JSON.stringify(items));
      localStorage.setItem('currentPage', String(page));
    } catch (storageError) {
      console.warn('Could not save to localStorage:', storageError);
    }
    this.error = null;
  } catch (error) {
    this.error = error as Error;
    console.error('Error fetching items:', error);
  } finally {
    this.loading = false;
  }
},
    cleanupLocalStorage(): void {
      try {
        // Remove non-critical items from localStorage
        localStorage.removeItem('storedItems');
        // Keep only essential data like user authentication

        // Try to store only essential item data
        if (this.items.length > 0) {
          // Store only a limited number of items or simplified versions
          const simplifiedItems = this.items.slice(0, 50).map(item => ({
            id: item.id,
            title: item.name,
            status: item.status
          }));
          localStorage.setItem('storedItems', JSON.stringify(simplifiedItems));
        }
      } catch (error) {
        console.warn('Failed to clean up localStorage:', error);
        // If all else fails, clear everything
        localStorage.clear();
      }
    },

    async isItemBookmarked(itemId: number): Promise<boolean> {
      return this.bookmarkedItems.includes(itemId);
    },

 async addBookmark(itemId: number): Promise<void> {
   try {
     const success = await bookmarkService.bookmarkItem(itemId);

     if (success && !this.bookmarkedItems.includes(itemId)) {
       this.bookmarkedItems.push(itemId);
     }
   } catch (error) {
     console.error('Error adding bookmark:', error);
     throw error;
   }
 },
    async getRecommendedItems(itemId: number): Promise<Item[]> {
      const response = await itemService.getRecommendedItems(itemId);
      console.log('Fetched recommended items:', response);

      return response;
    },

    async bookmarkItem(itemId: number): Promise<void> {
      const response = await bookmarkService.bookmarkItem(itemId);
      console.log('Response from bookmarking item:', response);
    },

    async removeBookmark(itemId: number): Promise<void> {
      try {
        const success = await bookmarkService.unbookmarkItem(itemId);

        if (success) {
          this.bookmarkedItems = this.bookmarkedItems.filter(id => id !== itemId);
          // Save to localStorage
          this.saveBookmarksToStorage();
        }
      } catch (error) {
        console.error('Error removing bookmark:', error);
        throw error;
      }
    },


async fetchUserBookmarks(): Promise<void> {
   try {
     // const bookmarks = await bookmarkService.getUserBookmarks();
     // Handle both possible structures
     this.bookmarkedItems = bookmarks.map((bookmark: any) => {
       // If the bookmark has an item object with an id
       if (bookmark.item && bookmark.item.id) {
         return bookmark.item.id;
       }
       // If the bookmark has a direct itemId property
       else if (bookmark.itemId) {
         return bookmark.itemId;
       }
       // If the bookmark itself has an id
       else if (bookmark.id) {
         return bookmark.id;
       }
       return null;
     }).filter(id => id !== null);

     // Save to localStorage after fetching from server
     this.saveBookmarksToStorage();
   } catch (error) {
     console.error('Error fetching user bookmarks:', error);
   }
 },
    // Save bookmarks to localStorage
    saveBookmarksToStorage(): void {
      localStorage.setItem('bookmarkedItems', JSON.stringify(this.bookmarkedItems));
    },

    // Restore bookmarks from localStorage
    restoreBookmarks(): boolean {
    const storedBookmarks = localStorage.getItem('bookmarkedItems');
    if (storedBookmarks) {
      this.bookmarkedItems = JSON.parse(storedBookmarks);
      return true;
    }
    return false;
  },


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
        const response = await reservedItemService.reserveItem(itemId, userId);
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
      await router.push({
        name: 'AllUserPosts',
        query: { tab: 'active' } // This could be used to activate the active tab
      });
      return response;
    },

    async unreserveItem(itemId: number): Promise<string> {
      try {
        // Call the service to unreserve in the backend
        const response = await reservedItemService.unreserveItem(itemId);

        // Explicitly update the item status in the store
        const itemIndex = this.items.findIndex(item => item.id === itemId);
        if (itemIndex !== -1) {
          // Create a new item object with updated status
          this.items[itemIndex] = {
            ...this.items[itemIndex],
            status: 'AVAILABLE' // Make sure this matches whatever your backend uses
          };

          // Update localStorage
          localStorage.setItem('storedItems', JSON.stringify(this.items));
          console.log('Item status updated in store to:', this.items[itemIndex].status);
        } else {
          console.warn('Item not found in store after unreserving:', itemId);
        }

        return response;
      } catch (error) {
        console.error('Error unreserving item in store:', error);
        throw error;
      }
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
      await router.push({
        name: 'AllUserPosts',
        query: { tab: 'active' } // This could be used to activate the active tab
      });
      return response;
    },
  }
})
