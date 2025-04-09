/**
 * @fileoverview Service for managing reserved items, extending the base service functionality.
 */

import BaseService from "../baseService";
import type { Item, Location } from "@/types/types";

/**
 * Service class for handling item reservation operations.
 * @extends BaseService
 */
class ReservedItemService extends BaseService {
  /**
   * Creates a new ReservedItemService instance.
   * Initializes the base service with 'reserve' endpoint.
   */
  constructor() {
    super('reserve');
  }

  /**
   * Reserves an item for a specific user.
   *
   * @param itemId - The ID of the item to reserve
   * @param userId - The ID of the user making the reservation, or null
   * @returns Promise<string> A promise that resolves to the reservation confirmation
   */
  async reserveItem(itemId: number, userId: string | null): Promise<string> {
    console.log('Reserving item with ID:', itemId);
    return await this.post(`${itemId}`, null, {
      params: { userId },
    })
  }

  /**
   * Cancels a reservation for an item.
   *
   * @param itemId - The ID of the item to unreserve
   * @returns Promise<string> A promise that resolves to the cancellation confirmation
   */
  async unreserveItem(itemId: number): Promise<string> {
    console.log('Unreserving item with ID:', itemId);
    const response = await this.post(`${itemId}/cancelReservation`, null)
    console.log('Response from unreserving item:', response)
    return response
  }
}

export const reservedItemService = new ReservedItemService();
