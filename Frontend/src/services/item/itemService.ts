import BaseService from "../baseService";
import type {Item} from "@/types/types";

class ItemService extends BaseService {

  constructor() {
    super('items');
  }

  async getItems(): Promise<any> {
    return await this.get();
  }

  async addItem(newItem: Omit<Item, 'id'>): Promise<any> {
    return await this.post("/", newItem);
  }
}

export const itemService = new ItemService();
