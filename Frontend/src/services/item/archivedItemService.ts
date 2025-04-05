import BaseService from "../baseService";
import type { Item, Location } from "@/types/types";
import {useRouter} from "vue-router";
const router = useRouter()

class ArchivedItemService extends BaseService {
  constructor() {
    super('archive');
  }

 async archiveItem(itemId: number): Promise<string> {
    const response = await this.post(`items/${itemId}`, {});
    console.log('Response from archiving item:', response);
   return response;
  }

  async unarchiveItem(itemId: number): Promise<string> {
    const response = await this.post(`items/${itemId}/restore`, {});
    console.log('Response from unarchiving item:', response);
    return response;
  }
}

export const archivedItemService = new ArchivedItemService();
