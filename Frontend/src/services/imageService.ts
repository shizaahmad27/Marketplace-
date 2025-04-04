import BaseService from './baseService'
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

  async updateProfilePicture(data: FormData): Promise<string> {
    try {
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
