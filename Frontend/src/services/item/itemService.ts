import BaseService from "../baseService";
import type { Item, Location } from "@/types/types";
import router from "@/router";

class ItemService extends BaseService {
  constructor() {
    super('items');
  }

  async getItemById(itemId: number): Promise<Item> {
    try {
      const response = await this.get(`${itemId}`);
      return response.data || response;
    } catch (error: any) {
      console.error('Error fetching item:', error);
      throw new Error(error.response?.data?.message || "Failed to load item data");
    }
  }

  async getItems(): Promise<Item[]> {
    const response = await this.get();
    console.log('Fetched items:', response);

    if (response && typeof response === 'object' && Array.isArray(response.items)) {
      return response.items;
    }

    return Array.isArray(response) ? response : [];
  }

  async buyItem(itemId: number): Promise<boolean> {
    const buyerId = localStorage.getItem('userId');
    const response = await this.post('buy', {
      itemId: itemId.toString(),
      buyerId: buyerId?.toString()
    });
    console.log('Response from buying item:', response);
    return response;
  }
  async getRecommendedItems(itemId: number): Promise<Item[]> {
    const response = await this.get(`recommendations/${itemId}`);
    console.log('Fetched recommended items based on item:', response);

    if (response && typeof response === 'object' && Array.isArray(response.items)) {
      return response.items;
    }

    return Array.isArray(response) ? response : [];
  }

  async addItem(newItem: Omit<Item, 'id'>): Promise<Item> {
    console.log('Adding new item by seller:', newItem.seller.id);
    const response = await this.post('add', newItem);
    console.log('Response from adding item:', response);
    return response;
  }

  async deleteItem(itemId: number): Promise<void> {
    const response = await this.delete(`${itemId}`);
    console.log('Response from deleting item:', response);
  }

  async updateItem(itemId: number, updatedItem: Partial<Item>): Promise<Item> {
    console.log('Updating item with ID:', itemId, 'with data:', updatedItem);
    const response = await this.put(`update/${itemId}`, updatedItem);
    console.log('Response from updating item:', response);
    return response;
  }

  // In your itemService.ts
  async reserveItem(itemId: number, userId: string | null): Promise<string> {
    const response = await this.post(`${itemId}/reserve`, null, {
      params: { userId }
    });
    return response;
  }

 async unreserveItem(itemId: number): Promise<string> {
   const response = await this.post(`${itemId}/cancelReservation`, null);
   console.log('Response from unreserving item:', response);

   await router.push({ path: '/user/posts' });

   await this.getItems();
   return response;
 }

  calculateDistance(origin: Location, destination: Location): number {
    const parseCoordinate = (coordinate: string): number => {
      const value = parseFloat(coordinate.trim());
      return isNaN(value) ? NaN : value;
    };

    const originLat = parseCoordinate(origin.latitude);
    const originLon = parseCoordinate(origin.longitude);
    const destLat = parseCoordinate(destination.latitude);
    const destLon = parseCoordinate(destination.longitude);

    if (
      isNaN(originLat) ||
      isNaN(originLon) ||
      isNaN(destLat) ||
      isNaN(destLon)
    ) {
      throw new Error('Invalid coordinates');
    }

    const toRadians = (degree: number) => degree * (Math.PI / 180);
    const R = 6371;
    const dLat = toRadians(destLat - originLat);
    const dLon = toRadians(destLon - originLon);
    const a =
      Math.sin(dLat / 2) *
      Math.sin(dLat / 2) +
      Math.sin(dLon / 2) *
      Math.sin(dLon / 2) *
      Math.cos(toRadians(originLat)) *
      Math.cos(toRadians(destLat));
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

    const distance = R * c;
    return distance;
  }
}

export const itemService = new ItemService();
