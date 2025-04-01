import BaseService from "../baseService";
import type { Item } from "@/types/types";
import type { Image } from "@/types/types";

class ItemService extends BaseService {

  constructor() {
    super('items');
  }

  async getItems(): Promise<Item[]> {
    const response = await this.get();
    console.log('Fetched items:', response);  // Logging based on the correct property
    return response;
  }

  async addItem(newItem: Omit<Item, 'id'>): Promise<Item> {
    console.log('Adding item:', newItem.name);  // Logging based on the correct property
    return await this.post("add", newItem);
  }
}

export const itemService = new ItemService();
