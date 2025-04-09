/**
 * @fileoverview Service for handling search functionality and item recommendations.
 */

import BaseService from '@/services/baseService.ts'
import { Item } from '@/types/types.ts'

/**
 * Service class for search operations and item recommendations.
 * @extends BaseService
 */
class SearchService extends BaseService {
  /**
   * Creates a new SearchService instance.
   * Initializes the base service with 'search' endpoint.
   */
  constructor() {
    super('search');
  }

  /**
   * Retrieves recommended items for a specific user.
   *
   * @param userId - The ID of the user to get recommendations for
   * @returns Promise<Item[]> A promise that resolves to an array of recommended items
   */
  async getRecommendedItems(userId: number): Promise<Item[]> {
    console.log('Fetching recommended items for user ID:', userId);
    const response = await this.get(`recommendations/${userId}`);
    console.log('Recommended items:', response);
    return response;
  }

  /**
   * Searches for items based on a query string.
   *
   * @param query - The search query string
   * @param userId - The ID of the user performing the search
   * @returns Promise<void> A promise that resolves when the search is complete
   */
  async searchItems(query: string, userId: number): Promise<void> {
    console.log('Searching items with query:', query);
    const response = await this.post(`query`, {}, {
      params: {
        query: query,
        userId: userId
      }
    });
    console.log('Search results:', response);
  }
}

export const searchService = new SearchService();
