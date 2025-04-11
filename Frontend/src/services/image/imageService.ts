/**
 * @fileoverview Service for managing image uploads, retrieval, and manipulation.
 */

import BaseService from '../baseService'
import type { Image, Item } from '@/types/types'

/**
 * Service class for handling all image-related operations.
 * @extends BaseService
 */
class ImageService extends BaseService {
  /**
   * Creates a new ImageService instance.
   * Initializes the base service with 'images' endpoint.
   */
  constructor() {
    super('images')
  }

  /**
   * Retrieves all images.
   *
   * @returns Promise<Image[]> A promise that resolves to an array of image objects
   */
  async getImage(): Promise<Image[]> {
    const response = await this.get()
    return response
  }

  /**
   * Adds a new image to the system.
   *
   * @param data - FormData containing the image file and metadata
   * @returns Promise<Image> A promise that resolves to the newly created image object
   */
  async addImage(data: FormData): Promise<Image> {
    // console.log("add Image with FormData:", data);
    return await this.post('add', data)
  }

  /**
   * Retrieves all images associated with a specific item.
   *
   * @param itemId - The ID of the item to get images for
   * @returns Promise<Image[]> A promise that resolves to an array of image objects, or an empty array if none found
   */
  async getAllImagesForItem(itemId: number): Promise<Image[]> {
    try {
      const response = await this.get(`item/${itemId}`)
      return response || []
    } catch (error) {
      console.error('Error fetching all images for item:', error)
      return []
    }
  }

  /**
   * Retrieves the primary image for a specific item.
   *
   * @param itemId - The ID of the item to get the primary image for
   * @returns Promise<Image|null> A promise that resolves to the primary image object, or null if not found
   */
  async getPrimaryImageForItem(itemId: number): Promise<Image | null> {
    try {
      const response = await this.get(`item/${itemId}/primary`)
      return response || null
    } catch (error) {
      console.error('Error fetching primary image for item:', error)
      return null
    }
  }

  /**
   * Sets an image as the primary one for a specific item.
   *
   * @param imageId - The ID of the image to set as primary
   * @param itemId - The ID of the item to update
   * @returns Promise<boolean> A promise that resolves to true if successful, false otherwise
   */
  async setImageAsPrimary(imageId: number, itemId: number): Promise<boolean> {
    try {
      // Pass itemId as a query parameter instead of in the request body
      await this.put(`${imageId}/primary?itemId=${itemId}`, {})
      return true
    } catch (error) {
      console.error('Error setting image as primary:', error)
      return false
    }
  }

  /**
   * Deletes an image from the system.
   *
   * @param imageId - The ID of the image to delete
   * @returns Promise<boolean> A promise that resolves to true if successful, false otherwise
   */
  async deleteImage(imageId: number): Promise<boolean> {
    try {
      await this.delete(`${imageId}`)
      return true
    } catch (error) {
      console.error('Error deleting image:', error)
      return false
    }
  }
  async getImagesForItems(items :Item[]): Promise<Image[]> {
    try {
      const response = await this.post('items/primary', items)
      console.log("getImagesForItems response:", response)
      return response || []
    } catch (error) {
      console.error('Error fetching images for items:', error)
      return []
    }
  }

  /**
   * Updates a user's profile picture.
   *
   * @param data - FormData containing the new profile picture
   * @returns Promise<string> A promise that resolves to the file path of the updated profile picture
   * @throws Error If there's an error during the update process or invalid response format
   */
  async updateProfilePicture(data: FormData): Promise<string> {
    try {
      console.log("Updating profile picture with data:", data)
      const response = await this.post('profile', data)
      console.log("Profile picture update response:", response)

      // If the backend returns the filepath directly
      if (typeof response === 'string') {
        return response
      }

      // Fallback for unexpected response format
      console.error("Unexpected response format:", response)
      throw new Error("Invalid response format from server")
    } catch (error) {
      console.error("Error in updateProfilePicture service:", error)
      throw error
    }
  }
}

export const imageService = new ImageService()
