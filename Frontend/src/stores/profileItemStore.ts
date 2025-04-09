import { defineStore } from 'pinia'
import type { Item } from '@/types/types'
import { itemService } from '@/services/item/itemService'
import { useUserStore } from '@/stores/userStore'
import { bookmarkService } from '@/services/bookmark/bookmarkService.ts'

export const useProfileItemStore = defineStore('profileItems', {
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
    async fetchProfileItemsByUserId(userId: number) {
      try {
        const result = await itemService.fetchProfileItemsByUserId(userId)
        console.log('Fetched profile items:', result)

        // Ensure items is always an array
        this.items = Array.isArray(result) ? result : []

        // Process items into the respective categories

        // Process all other item categories
        this.getUserArchivedItems(userId)
        this.getUserReservedItems(userId)
        this.getUserActiveItems(userId)
        this.getUserBoughtItems(userId)
        this.getUserSoldItems(userId)

        return this.items
      } catch (error) {
        console.error('Error fetching profile items:', error)
        this.items = []
        return []
      }
    },

    async getUserBookmarks(userId: number) {
      try {
        const bookmarkedItems = await bookmarkService.getBookmarksByUserId(userId)
        console.log('Bookmarked IDs:', bookmarkedItems)

        // Create a deep clone to break reactivity (IMPORTANT)
        this.bookmarkedItems = JSON.parse(JSON.stringify(bookmarkedItems))
        console.log('Fetched bookmarks (after deep clone):', this.bookmarkedItems)
      } catch (error) {
        console.error('Error getting user bookmarks:', error)
        this.bookmarkedItems = []
      }
    },

    getUserArchivedItems(userId: number) {
      console.log('Getting archived items for user ID:', userId)

      if (!Array.isArray(this.items)) {
        this.archivedItems = []
        return
      }

      // Debug the values we're seeing
      this.items.forEach(item => {
        if (item && item.archived) {
          console.log(`Item ${item.id} archived: ${item.archived}, type: ${typeof item.archived}, seller ID: ${item.seller?.id}`)
        }
      })

      const archivedItems = this.items.filter(
        (item) => item && item.archived === true && item.seller?.id === userId
      )

      // Create a deep clone to break reactivity
      this.archivedItems = JSON.parse(JSON.stringify(archivedItems))
      console.log('Fetched archived items:', this.archivedItems)
    },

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

    getUserActiveItems(userId: number) {
      console.log('Getting active listed items for user ID:', userId)

      if (!Array.isArray(this.items)) {
        this.activeItems = []
        return
      }

      const activeItems = this.items.filter(
        (item) => item && item.status === 'AVAILABLE' && item.seller?.id === userId,
      )

      // Create a deep clone to break reactivity
      this.activeItems = JSON.parse(JSON.stringify(activeItems))
      console.log('Fetched active items:', this.activeItems)
    },

    getUserBoughtItems(userId: number) {
      console.log('Getting bought items for user ID:', userId)

      if (!Array.isArray(this.items)) {
        this.boughtItems = []
        return
      }

      const boughtItems = this.items.filter(
        (item) => item && item.status === 'SOLD' && item.buyer?.id === userId,
      )

      // Create a deep clone to break reactivity
      this.boughtItems = JSON.parse(JSON.stringify(boughtItems))
      console.log('Fetched bought items:', this.boughtItems)
    },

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
  }
})
