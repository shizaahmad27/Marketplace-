import {defineStore} from 'pinia'
import type {Image} from '@/types/types'
import {imageService} from '@/services/imageService'

export const useImageStore = defineStore('images', {
  state: () => ({
    images: [] as Image[]
  }),
  actions: {
    async fetchImages() {
      this.images = await imageService.getImage()
    },

    async getImageById(id: number) {
      const image = this.images.find(image => image.id === id)
      if (image) {
        return image
      } else {
        throw new Error(`Image with id ${id} not found`)
      }
    },

    getImageByItemId(itemId: number) {
      return this.images.find(image => image.item.id === itemId);
    },

    // Updated to accept FormData
    async addImage(formData: FormData) {
      console.log("store addImage with FormData:", formData)
      try {
        const addedImage = await imageService.addImage(formData)
        if (addedImage) {
          this.images.push(addedImage)
        }
        return addedImage
      } catch (error) {
        console.error("Error adding image:", error)
        throw error
      }
    },
    async updateProfilePicture(formData: FormData) {
      try {
        // The service now returns a filepath string, not an Image object
        const response = await imageService.updateProfilePicture(formData)


        // We're not storing image objects anymore for profile pictures,
        // just returning the filepath
        return response
      } catch (error) {
        console.error("Error updating profile picture:", error)
        throw error
      }
    },

    getItemImagesMap() {
      const ImageMap: Record<number, string> = {};

      if (!Array.isArray(this.images)) {
        this.images.forEach(image => {
          if (image.item && image.item.id && image.url) {
            imageMap[image.item.id] = image.url;
          }
        });
      }
      return ImageMap;
    }
  }
})
