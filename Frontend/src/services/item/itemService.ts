import BaseService from "../baseService";
import type { Item } from "@/types/types";

class ItemService extends BaseService {

  constructor() {
    super('items');
  }

  async getItems(): Promise<Item[]> {
    return await this.get();
  }

  async addItem(newItem: Omit<Item, 'id'>): Promise<Item> {
    console.log('Adding item:', newItem.name);  // Logging based on the correct property
    return await this.post("add", newItem);
  }
}

export const itemService = new ItemService();
