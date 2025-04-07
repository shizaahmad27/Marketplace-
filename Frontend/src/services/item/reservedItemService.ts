import BaseService from "../baseService";
import type { Item, Location } from "@/types/types";


class ReservedItemService extends BaseService {
  constructor() {
    super('reserve');
  }

  // In your itemService.ts
  async reserveItem(itemId: number, userId: string | null): Promise<string> {
    console.log('Reserving item with ID:', itemId);
    return await this.post(`${itemId}`, null, {
      params: { userId },
    })
  }

  async unreserveItem(itemId: number): Promise<string> {
    console.log('Unreserving item with ID:', itemId);
    const response = await this.post(`${itemId}/cancelReservation`, null)
    console.log('Response from unreserving item:', response)
    return response
  }
}

export const reservedItemService = new ReservedItemService();
