import { defineStore } from 'pinia'
import type { Item } from '@/types/types'
import { itemService } from '@/services/item/itemService'
import { bookmarkService } from '@/services/bookmark/bookmarkService'
import { archivedItemService } from '@/services/item/archivedItemService'
import { reservedItemService } from '@/services/item/reservedItemService'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth.ts'

/**
 * Pinia store for managing items in the application.
 * This store handles the fetching, bookmarking, reserving, and archiving of items.
 */
export const useItemStore = defineStore('items', {
  state: () => ({
    items: [] as Item[],
    bookmarkedItems: [] as number[],
    loading: false,
    error: null as Error | null,
  }),

  actions: {
    /**
     * Fetches a list of available items from the itemService.
     * @param page - The page number for pagination.
     * @param size - The number of items to fetch per page.
     * @returns Promise<void> A promise that resolves when the items have been fetched.
     */
    async fetchItems(page: number, size: number): Promise<void> {
      this.loading = true
      try {
        const items = await itemService.getAvailableItems()
        this.items = items
        this.error = null
      } catch (error) {
        this.error = error as Error
        console.error('Error fetching items:', error)
      } finally {
        this.loading = false
      }
    },

    /**
     * Cleans up localStorage by removing non-critical data.
     * It keeps only essential item data in the localStorage.
     */
    cleanupLocalStorage(): void {
      try {
        localStorage.removeItem('storedItems') // Remove non-critical items
        if (this.items.length > 0) {
          // Store only a limited number of items or simplified versions
          const simplifiedItems = this.items.slice(0, 50).map((item) => ({
            id: item.id,
            title: item.name,
            status: item.status,
          }))
          localStorage.setItem('storedItems', JSON.stringify(simplifiedItems))
        }
      } catch (error) {
        console.warn('Failed to clean up localStorage:', error)
        localStorage.clear() // If error occurs, clear everything
      }
    },

    /**
     * Checks if an item is bookmarked by its ID.
     * @param itemId - The ID of the item to check.
     * @returns Promise<boolean> A promise that resolves to `true` if the item is bookmarked, otherwise `false`.
     */
    async isItemBookmarked(itemId: number): Promise<boolean> {
      const authStore = useAuthStore()
      let userId = authStore.user?.id
      if (!userId) {
        await authStore.fetchUserProfile()
        userId = authStore.user?.id
        if (!userId) {
          return false
        }
      }
      return await bookmarkService.checkBookmarkStatus(itemId, userId)
    },

    /**
     * Adds an item to the bookmark list.
     * @param itemId - The ID of the item to bookmark.
     * @returns Promise<void> A promise that resolves when the item is bookmarked.
     */
    async addBookmark(itemId: number): Promise<void> {
      try {
        const success = await bookmarkService.bookmarkItem(itemId)
        if (success && !this.bookmarkedItems.includes(itemId)) {
          this.bookmarkedItems.push(itemId)
        }
      } catch (error) {
        console.error('Error adding bookmark:', error)
        throw error
      }
    },

    /**
     * Fetches recommended items based on the given item ID.
     * @param itemId - The ID of the item to get recommendations for.
     * @returns Promise<Item[]> A promise that resolves to a list of recommended items.
     */
    async getRecommendedItems(itemId: number): Promise<Item[]> {
      const response = await itemService.getRecommendedItems(itemId)
      console.log('Fetched recommended items:', response)
      return response
    },

    /**
     * Adds an item to the bookmark list.
     * This is a simpler version that just logs the response.
     * @param itemId - The ID of the item to bookmark.
     * @returns Promise<void> A promise that resolves when the item is bookmarked.
     */
    async bookmarkItem(itemId: number): Promise<void> {
      const response = await bookmarkService.bookmarkItem(itemId)
      console.log('Response from bookmarking item:', response)
    },

    /**
     * Removes an item from the bookmark list.
     * @param itemId - The ID of the item to unbookmark.
     * @returns Promise<void> A promise that resolves when the item is removed from bookmarks.
     */
    async removeBookmark(itemId: number): Promise<void> {
      try {
        const success = await bookmarkService.unbookmarkItem(itemId)
        if (success) {
          this.bookmarkedItems = this.bookmarkedItems.filter((id) => id !== itemId)
          this.saveBookmarksToStorage() // Save to localStorage
        }
      } catch (error) {
        console.error('Error removing bookmark:', error)
        throw error
      }
    },

    /**
     * Saves the current bookmarked items to localStorage.
     */
    saveBookmarksToStorage(): void {
      localStorage.setItem('bookmarkedItems', JSON.stringify(this.bookmarkedItems))
    },

    /**
     * Restores items from localStorage.
     * @returns boolean Returns `true` if items were restored, otherwise `false`.
     */
    restoreItems() {
      const storedItems = localStorage.getItem('storedItems')
      if (storedItems) {
        this.items = JSON.parse(storedItems)
        return true
      }
      return false
    },

    /**
     * Reserves an item by updating its status and saving to localStorage.
     * @param itemId - The ID of the item to reserve.
     * @returns Promise<boolean> A promise that resolves to `true` if the item was successfully reserved, otherwise `false`.
     */
    async reserveItem(itemId: number): Promise<boolean> {
      console.log('Reserving item with ID:', itemId)
      try {
        const userId = localStorage.getItem('userId')
        const response = await reservedItemService.reserveItem(itemId, userId)
        console.log('Response from reserving item:', response)

        if (response === 'Item reserved successfully') {
          const itemIndex = this.items.findIndex((item) => item.id === itemId)
          if (itemIndex !== -1) {
            this.items[itemIndex] = {
              ...this.items[itemIndex],
              status: 'RESERVED',
            }
            localStorage.setItem('storedItems', JSON.stringify(this.items))
          }
          return true
        }
        return false
      } catch (error) {
        console.error('Error reserving item:', error)
        return false
      }
    },

    /**
     * Retrieves an item by its ID.
     * @param itemId - The ID of the item to retrieve.
     * @returns Item The item with the specified ID, or `null` if not found.
     */
    getItemById(itemId: number): Item | null {
      if (!Array.isArray(this.items)) {
        console.warn('Items is not an array when searching by ID')
        return null
      }
      const item = this.items.find((item) => item.id === itemId)
      return item || null
    },

    /**
     * Fetches a specific item by its ID and updates the store.
     * @param itemId - The ID of the item to fetch.
     * @returns Promise<void> A promise that resolves when the item is fetched and updated.
     */
    async fetchItemById(itemId: number): Promise<void> {
      try {
        const updatedItem = await itemService.getItemById(itemId)
        const index = this.items.findIndex((item) => item.id === itemId)

        if (index !== -1) {
          this.items[index] = updatedItem
        } else {
          this.items.push(updatedItem)
        }
      } catch (error) {
        console.error('Error fetching item by ID:', error)
      }
    },

    /**
     * Retrieves a list of items belonging to a specific category.
     * @param categoryId - The ID of the category.
     * @returns Item[] A list of items in the specified category.
     */
    getItemsByCategory(categoryId: number) {
      if (!Array.isArray(this.items)) {
        console.warn('Items is not an array when filtering by category')
        return []
      }
      return this.items.filter((item) => item.category?.id === categoryId)
    },

    /**
     * Buys an item, updating its status to 'sold' in the store.
     * @param itemId - The ID of the item to buy.
     * @returns Promise<boolean> A promise that resolves to `true` if the purchase was successful, otherwise `false`.
     */
    async buyItem(itemId: number): Promise<boolean> {
      console.log('Buying item with ID:', itemId)
      const response = await itemService.buyItem(itemId)
      console.log('Response from buying item:', response)

      if (response === true) {
        const itemIndex = this.items.findIndex((item) => item.id === itemId)
        if (itemIndex !== -1) {
          this.items[itemIndex] = {
            ...this.items[itemIndex],
            status: 'sold',
          }
        }
      }
      return response
    },

    /**
     * Adds a new item to the list.
     * @param newItem - The new item to add.
     * @returns Promise<any> A promise that resolves with the response from the itemService.
     */
    async addItem(newItem: Omit<Item, 'id'>): Promise<any> {
      const response = await itemService.addItem(newItem)
      console.log('Response from adding item:', response)
      return response
    },

    /**
     * Deletes an item by its ID.
     * @param itemId - The ID of the item to delete.
     * @returns Promise<void> A promise that resolves when the item is deleted.
     */
    async deleteItem(itemId: number): Promise<void> {
      const response = await itemService.deleteItem(itemId)
      console.log('Response from deleting item:', response)
    },

    /**
     * Archives an item by updating its status to 'archived'.
     * @param itemId - The ID of the item to archive.
     * @returns Promise<string> A promise that resolves with the response from the archivedItemService.
     */
    async archiveItem(itemId: number): Promise<string> {
      const router = useRouter()
      const response = await archivedItemService.archiveItem(itemId)

      if (response) {
        const itemIndex = this.items.findIndex((item) => item.id === itemId)
        if (itemIndex !== -1) {
          this.items[itemIndex] = {
            ...this.items[itemIndex],
            status: 'archived',
          }
        }
      }
      await router.push({
        name: 'AllUserPosts',
        query: { tab: 'active' }, // Activate the 'active' tab after archiving
      })
      return response
    },

    /**
     * Unreserves an item, updating its status to 'AVAILABLE'.
     * @param itemId - The ID of the item to unreserve.
     * @returns Promise<string> A promise that resolves with the response from the reservedItemService.
     */
    async unreserveItem(itemId: number): Promise<string> {
      try {
        const response = await reservedItemService.unreserveItem(itemId)

        const itemIndex = this.items.findIndex((item) => item.id === itemId)
        if (itemIndex !== -1) {
          this.items[itemIndex] = {
            ...this.items[itemIndex],
            status: 'AVAILABLE', // Update status to available
          }

          localStorage.setItem('storedItems', JSON.stringify(this.items))
          console.log('Item status updated in store to:', this.items[itemIndex].status)
        }
        return response
      } catch (error) {
        console.error('Error unreserving item in store:', error)
        throw error
      }
    },

    /**
     * Unarchives an item, updating its status back to 'active'.
     * @param itemId - The ID of the item to unarchive.
     * @returns Promise<string> A promise that resolves with the response from the archivedItemService.
     */
    async unarchiveItem(itemId: number): Promise<string> {
      const router = useRouter()
      const response = await archivedItemService.unarchiveItem(itemId)

      if (response) {
        const itemIndex = this.items.findIndex((item) => item.id === itemId)
        if (itemIndex !== -1) {
          this.items[itemIndex] = {
            ...this.items[itemIndex],
            status: 'active',
          }
        }
      }
      await router.push({
        name: 'AllUserPosts',
        query: { tab: 'active' }, // Activate the 'active' tab after unarchiving
      })
      return response
    },
  },
})
