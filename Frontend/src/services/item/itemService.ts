import BaseService from "../baseService";
import type { Item } from "@/types/types";
import type { Image } from "@/types/types";

class ItemService extends BaseService {

  constructor() {
    super('items');
  }

  async getItems(): Promise<Item[]> {
    const response = await this.get();
    console.log('Fetched items:', response);

    // Check if response is an object with an items property
    if (response && typeof response === 'object' && Array.isArray(response.items)) {
      return response.items;
    }

    // Return the response if it's already an array, or empty array as fallback
    return Array.isArray(response) ? response : [];
  }

  async addItem(newItem: Omit<Item, 'id'>): Promise<Item> {
    console.log('Adding item:', newItem.name);  // Logging based on the correct property
    return await this.post("add", newItem);
  }
}

export const itemService = new ItemService();
