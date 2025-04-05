import {defineStore} from 'pinia'
import type {Image} from '@/types/types'
import {imageService} from '@/services/item/imageService'

export const useImageStore = defineStore('images', {
  state: () => ({
    images: [] as Image[]
  }),
  actions: {
    async fetchImages() {
      this.images = await imageService.getImage()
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

    getItemImagesMap() {
      const imageMap: Record<number, string> = {};

      if (Array.isArray(this.images)) {
        this.images.forEach(image => {
          if (image.item && image.item.id && image.url) {
            imageMap[image.item.id] = image.url;
          }
        });
      }

      return imageMap;
    }
  }
})
