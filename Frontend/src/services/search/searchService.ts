import BaseService from '@/services/baseService.ts'
import { Item } from '@/types/types.ts'

class SearchService extends BaseService {
  constructor() {
    super('search');
  }


  async getRecommendedItems(userId: number): Promise<Item[]> {
    console.log('Fetching recommended items for user ID:', userId);
    const response = await this.get(`recommendations/${userId}`);
    console.log('Recommended items:', response);
    return response;
  }

  async searchItems(query: string, userId :number): Promise<void>{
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
