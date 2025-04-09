import type { Item } from '@/types/types.ts'
import { searchService } from '@/services/search/searchService.ts'
import { defineStore } from 'pinia'

/**
 * Store for managing search functionality and search history
 * @returns Object Pinia store with state and actions for search operations
 */
export const useSearchStore = defineStore('search', {
  /**
   * State for search management
   */
  state: () => ({
    searches: [] as string[],
  }),
  actions: {
    /**
     * Fetches recommended items for a specific user
     * @param userId - ID of the user to get recommendations for
     * @returns Item[] Array of recommended items
     */
    async getRecommendedItems(userId: number): Promise<Item[]> {
      console.log('Fetching recommended items for user ID:', userId)
      const response = await searchService.getRecommendedItems(userId)
      console.log('Recommended items:', response)
      return response // It's already an Item[] array
    },

    /**
     * Searches for items based on query string and user ID
     * @param query - Search query string
     * @param userId - ID of the user performing the search
     */
    async searchItems(query: string, userId: number): Promise<void> {
      console.log('Searching items with query:', query)
      const response = await searchService.searchItems(query, userId)
      console.log('Search results:', response)
      this.searches.push(query)
    },
  },
})
