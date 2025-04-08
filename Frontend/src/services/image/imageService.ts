import BaseService from '../baseService'
import type { Image } from '@/types/types'

class ImageService extends BaseService {
  constructor() {
    super('images')
  }

  async getImage(): Promise<Image[]> {
    const response = await this.get()
    return response
  }

  // Accept a FormData payload instead of a plain object
  async addImage(data: FormData): Promise<Image> {
    // console.log("add Image with FormData:", data);
    return await this.post('add', data)
  }

  // Get all images for a specific item
  async getAllImagesForItem(itemId: number): Promise<Image[]> {
    try {
      const response = await this.get(`item/${itemId}`)
      return response || []
    } catch (error) {
      console.error('Error fetching all images for item:', error)
      return []
    }
  }

  // Get the primary image for an item (or the first available one)
  async getPrimaryImageForItem(itemId: number): Promise<Image | null> {
    try {
      const response = await this.get(`item/${itemId}/primary`)
      return response || null
    } catch (error) {
      console.error('Error fetching primary image for item:', error)
      return null
    }
  }

  // Set an image as the primary one for an item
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

  // Delete an image
  async deleteImage(imageId: number): Promise<boolean> {
    try {
      await this.delete(`${imageId}`)
      return true
    } catch (error) {
      console.error('Error deleting image:', error)
      return false
    }
  }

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
