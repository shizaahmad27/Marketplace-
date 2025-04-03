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
}

export const imageService = new ImageService()
