import { defineStore } from 'pinia'
import type { Item } from '@/types/types'
import { itemService } from '@/services/item/itemService'
import { bookmarkService } from '@/services/bookmark/bookmarkService.ts'
import { useItemStore } from '@/stores/itemStore.ts'

/**
 * Store for managing user profile items across different categories
 * @returns Object Pinia store with state and actions for profile item management
 */
export const useProfileItemStore = defineStore('profileItems', {
  /**
   * State for profile items management
   */
  state: () => ({
    items: [] as Item[],
    bookmarkedItems: [] as Item[],
    archivedItems: [] as Item[],
    reservedItems: [] as Item[],
    activeItems: [] as Item[],
    boughtItems: [] as Item[],
    soldItems: [] as Item[],
  }),

  actions: {
/**
 * Fetches all profile items for a specific user and categorizes them
 * @param userId - ID of the user whose items to fetch
 * @returns Item[] Array of all user's items
 */
async fetchProfileItemsByUserId(userId: number) {
  try {
    const result = await itemService.fetchProfileItemsByUserId(userId)
    console.log('Fetched profile items:', result)

    // Ensure result is properly assigned to this.items
    this.items = Array.isArray(result) ? result : []

    // Now process the items into their respective categories
    this.getUserArchivedItems(userId)
    this.getUserReservedItems(userId)
    this.getUserActiveItems(userId)
    this.getUserBoughtItems(userId)
    this.getUserSoldItems(userId)

    // Update the global item store without creating duplicates
    const itemStore = useItemStore()
    this.items.forEach(item => {
      // Only add items that don't already exist in the itemStore
      const existingItemIndex = itemStore.items.findIndex(i => i.id === item.id)
      if (existingItemIndex === -1) {
        itemStore.items.push(item)
      } else {
        // Update the existing item with the latest data
        itemStore.items[existingItemIndex] = item
      }
    })

    return this.items
  } catch (error) {
    console.error('Error fetching profile items:', error)
    this.items = []
    return []
  }
},

    /**
     * Fetches bookmarked items for a specific user
     * @param userId - ID of the user whose bookmarks to fetch
     */
    async getUserBookmarks(userId: number) {
      try {
        const bookmarkedItems = await bookmarkService.getBookmarksByUserId(userId)
        console.log('Bookmarked IDs:', bookmarkedItems)

        this.bookmarkedItems = Array.isArray(bookmarkedItems) ? bookmarkedItems : []
        console.log('Fetched bookmarks (after deep clone):', this.bookmarkedItems)
      } catch (error) {
        console.error('Error getting user bookmarks:', error)
        this.bookmarkedItems = []
      }
    },

    /**
     * Filters archived items for a specific user from the items array
     * @param userId - ID of the user whose archived items to filter
     */
    getUserArchivedItems(userId: number) {
      console.log('Getting archived items for user ID:', userId)

      if (!Array.isArray(this.items)) {
        this.archivedItems = []
        return
      }

      // Debug the values we're seeing
      this.items.forEach((item) => {
        if (item && item.archived) {
          console.log(
            `Item ${item.id} archived: ${item.archived}, type: ${typeof item.archived}, seller ID: ${item.seller?.id}`,
          )
        }
      })

      const archivedItems = this.items.filter(
        (item) => item && item.archived === true && item.seller?.id === userId,
      )

      // Create a deep clone to break reactivity
      this.archivedItems = JSON.parse(JSON.stringify(archivedItems))
      console.log('Fetched archived items:', this.archivedItems)
    },

    /**
     * Filters reserved items for a specific user from the items array
     * @param userId - ID of the user whose reserved items to filter
     */
    getUserReservedItems(userId: number) {
      console.log('Getting reserved items for user ID:', userId)

      if (!Array.isArray(this.items)) {
        this.reservedItems = []
        return
      }

      const reservedItems = this.items.filter(
        (item) => item && item.status === 'RESERVED' && item.buyer?.id === userId,
      )

      this.reservedItems = JSON.parse(JSON.stringify(reservedItems))
      console.log('Fetched reserved items:', this.reservedItems)
    },

    /**
     * Filters active (available) items listed by a specific user from the items array
     * @param userId - ID of the user whose active items to filter
     */
    getUserActiveItems(userId: number) {
      console.log('Getting active listed items for user ID:', userId)

      if (!Array.isArray(this.items)) {
        this.activeItems = []
        return
      }

      const activeItems = this.items.filter(
        (item) =>
          item &&
          item.status === 'AVAILABLE' &&
          item.archived === false &&
          item.seller?.id === userId,
      )

      // Create a deep clone to break reactivity
      this.activeItems = JSON.parse(JSON.stringify(activeItems))
      console.log('Fetched active items:', this.activeItems)
    },

    /**
     * Filters items purchased by a specific user from the items array
     * @param userId - ID of the user whose purchased items to filter
     */
    getUserBoughtItems(userId: number) {
      console.log('Getting bought items for user ID:', userId)

      console.log('Total items are; ', this.items)
      if (!Array.isArray(this.items)) {
        this.boughtItems = []
        return
      }
      const boughtItems = this.items.filter(
        (item) => item && item.status === 'SOLD' && item.buyer?.id === userId,
      )
      console.log(
        'After filter by buyer id',
        userId,
        " and status: 'SOLD',  bought items are: ",
        boughtItems,
      )

      this.boughtItems = JSON.parse(JSON.stringify(boughtItems))
      console.log('Fetched bought items:', this.boughtItems)
    },

    /**
     * Filters items sold by a specific user from the items array
     * @param userId - ID of the user whose sold items to filter
     */
    getUserSoldItems(userId: number) {
      console.log('Getting sold items for user ID:', userId)

      if (!Array.isArray(this.items)) {
        this.soldItems = []
        return
      }

      const soldItems = this.items.filter(
        (item) => item && item.status === 'SOLD' && item.seller?.id === userId,
      )

      // Create a deep clone to break reactivity
      this.soldItems = JSON.parse(JSON.stringify(soldItems))
      console.log('Fetched sold items:', this.soldItems)
    },
  },
})
