import BaseService from '../baseService'
import type { Item, Location } from '@/types/types'
import router from '@/router'

/**
 * Service for managing items
 * Provides functionality to fetch, create, update, and delete items
 * @extends BaseService
 */
class ItemService extends BaseService {
  /**
   * Creates a new ItemService instance
   * Uses 'items' as the base endpoint
   */
  constructor() {
    super('items')
  }

  /**
   * Fetches an item by its ID
   * @param itemId - ID of the item to fetch
   * @returns Promise<Item> The requested item
   * @throws Error If item retrieval fails
   */
  async getItemById(itemId: number): Promise<Item> {
    try {
      const response = await this.get(`${itemId}`)
      return response.data || response
    } catch (error: any) {
      console.error('Error fetching item:', error)
      throw new Error(error.response?.data?.message || 'Failed to load item data')
    }
  }

  /**
   * Fetches all items associated with a specific user's profile
   * @param userId - ID of the user whose items to fetch
   * @returns Promise<Item[]> Array of items belonging to the user
   */
  async fetchProfileItemsByUserId(userId: number): Promise<Item[]> {
    const response = await this.get(`user/${userId}`);
    console.log('Fetched profile items:', response)
    return response;
  }

  /**
   * Fetches all available (non-sold, non-archived) items
   * @returns Promise<Item[]> Array of available items
   */
  async getAvailableItems(): Promise<Item[]> {
    const response = await this.get('available')
    console.log('Fetched available items:', response)
    return response;
  }

  /**
   * Fetches items with pagination
   * @param page - Page number to fetch
   * @param pageSize - Number of items per page
   * @returns Promise<Item[]> Array of items for the requested page
   */
  async getItems(page = 1, pageSize = 20): Promise<Item[]> {
    const response = await this.get('', {
      params: { page, pageSize }
    });

    console.log('Fetched items:', response);

    if (response && typeof response === 'object' && Array.isArray(response.items)) {
      return response.items;
    }

    return Array.isArray(response) ? response : [];
  }

  /**
   * Purchases an item by marking it as sold to the current user
   * @param itemId - ID of the item to purchase
   * @returns Promise<boolean> True if purchase was successful
   */
  async buyItem(itemId: number): Promise<boolean> {
    const buyerId = localStorage.getItem('userId')
    const response = await this.post('buy', {
      itemId: itemId.toString(),
      buyerId: buyerId?.toString(),
    })
    console.log('Response from buying item:', response)
    return response
  }

  /**
   * Fetches recommended items based on a specific item
   * @param itemId - ID of the reference item
   * @returns Promise<Item[]> Array of recommended items
   */
  async getRecommendedItems(itemId: number): Promise<Item[]> {
    const response = await this.get(`recommendations/${itemId}`)
    console.log('Fetched recommended items based on item:', response)

    if (response && typeof response === 'object' && Array.isArray(response.items)) {
      return response.items
    }

    return Array.isArray(response) ? response : []
  }

  /**
   * Creates a new item
   * @param newItem - Item data without ID
   * @returns Promise<Item> The created item with assigned ID
   */
  async addItem(newItem: Omit<Item, 'id'>): Promise<Item> {
    console.log('Adding new item by seller:', newItem.seller.id)
    const response = await this.post('add', newItem)
    console.log('Response from adding item:', response)
    return response
  }

  /**
   * Deletes an item by its ID
   * @param itemId - ID of the item to delete
   */
  async deleteItem(itemId: number): Promise<void> {
    const response = await this.delete(`${itemId}`)
    console.log('Response from deleting item:', response)
  }

  /**
   * Updates an existing item
   * @param itemId - ID of the item to update
   * @param updatedItem - Item fields to update
   * @returns Promise<Item> The updated item
   */
  async updateItem(itemId: number, updatedItem: Partial<Item>): Promise<Item> {
    console.log('Updating item with ID:', itemId, 'with data:', updatedItem)
    const response = await this.put(`update/${itemId}`, updatedItem)
    console.log('Response from updating item:', response)
    return response
  }

  /**
   * Calculates the distance between two locations using the Haversine formula
   * @param origin - Starting location
   * @param destination - Ending location
   * @returns number Distance in kilometers
   * @throws Error If coordinates are invalid
   */
  calculateDistance(origin: Location, destination: Location): number {
    const parseCoordinate = (coordinate: string): number => {
      const value = parseFloat(coordinate.trim())
      return isNaN(value) ? NaN : value
    }

    const originLat = parseCoordinate(origin.latitude)
    const originLon = parseCoordinate(origin.longitude)
    const destLat = parseCoordinate(destination.latitude)
    const destLon = parseCoordinate(destination.longitude)

    if (isNaN(originLat) || isNaN(originLon) || isNaN(destLat) || isNaN(destLon)) {
      throw new Error('Invalid coordinates')
    }

    const toRadians = (degree: number) => degree * (Math.PI / 180)
    const R = 6371
    const dLat = toRadians(destLat - originLat)
    const dLon = toRadians(destLon - originLon)
    const a =
      Math.sin(dLat / 2) * Math.sin(dLat / 2) +
      Math.sin(dLon / 2) *
      Math.sin(dLon / 2) *
      Math.cos(toRadians(originLat)) *
      Math.cos(toRadians(destLat))
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

    return R * c
  }
}

export const itemService = new ItemService()
