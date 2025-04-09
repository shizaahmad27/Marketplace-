import BaseService from "../baseService";
import type { Item, Location } from "@/types/types";
import {useRouter} from "vue-router";
const router = useRouter()

/**
 * Service for managing archived items
 * Provides functionality to archive and unarchive items
 * @extends BaseService
 */
class ArchivedItemService extends BaseService {
  /**
   * Creates a new ArchivedItemService instance
   * Uses 'archive' as the base endpoint
   */
  constructor() {
    super('archive');
  }

  /**
   * Archives an item by its ID
   * @param itemId - ID of the item to archive
   * @returns Promise<string> Response message from the server
   */
  async archiveItem(itemId: number): Promise<string> {
    const response = await this.post(`items/${itemId}`, {});
    console.log('Response from archiving item:', response);
    return response;
  }

  /**
   * Restores (unarchives) an item by its ID
   * @param itemId - ID of the item to unarchive
   * @returns Promise<string> Response message from the server
   */
  async unarchiveItem(itemId: number): Promise<string> {
    const response = await this.post(`items/${itemId}/restore`, {});
    console.log('Response from unarchiving item:', response);
    return response;
  }
}

export const archivedItemService = new ArchivedItemService();
