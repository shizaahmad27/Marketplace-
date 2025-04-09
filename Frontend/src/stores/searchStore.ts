import type { Item } from '@/types/types.ts'
      import { searchService } from '@/services/search/searchService.ts'
      import { defineStore } from 'pinia'

      export const useSearchStore = defineStore('search', {
        state: () => ({
          searches: [] as string[],
        }),
        actions: {
          async getRecommendedItems(userId: number): Promise<Item[]> {
            console.log('Fetching recommended items for user ID:', userId)
            const response = await searchService.getRecommendedItems(userId)
            console.log('Recommended items:', response)
            return response // It's already an Item[] array
          },

          async searchItems(query: string, userId: number): Promise<void> {
            console.log('Searching items with query:', query)
            const response = await searchService.searchItems(query, userId)
            console.log('Search results:', response)
            this.searches.push(query)
          },
        },
      })
