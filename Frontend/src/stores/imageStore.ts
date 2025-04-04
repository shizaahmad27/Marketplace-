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
        const updatedImage = await imageService.updateProfilePicture(formData)
        await imageService.getImage()
        if (updatedImage) {
          // Replace existing image if it exists, otherwise add new one
          const index = this.images.findIndex(img => img.id === updatedImage.id)
          if (index !== -1) {
            this.images[index] = updatedImage
          } else {
            this.images.push(updatedImage)
          }
        }
        return updatedImage
      } catch (error) {
        console.error("Error updating profile picture:", error)
        throw error
      }
    }
  }

})
