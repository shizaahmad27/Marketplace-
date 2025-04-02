// stores/imageStore.ts
import { defineStore } from 'pinia'
import type { Image } from '@/types/types'
import { imageService } from '@/services/item/imageService'

export const useImageStore= defineStore('images', {
  state: () => ({
    images: [] as Image[]
  }),
  actions: {
    async fetchImages() {
      this.images = await imageService.getImage()
    },

    async addImage(newImage: Omit<Image, 'id'>) {
      console.log("store addImage:", newImage)
      try {
        const addedImage = await imageService.addImage(newImage)
        console.log("addedImage : " , addedImage.id)
        if (addedImage) {
          this.images.push(addedImage)
        }
        return addedImage
      } catch (error) {
        console.error("Error adding image:", error)
        throw error
      }
    }
  }
})


