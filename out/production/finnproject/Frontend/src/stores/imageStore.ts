import { defineStore } from 'pinia'
import type { Image } from '@/types/types'
import { imageService } from '@/services/imageService'

export const useImageStore = defineStore('images', {
  state: () => ({
    images: [] as Image[],
    itemImagesCollection: new Map<number, Image[]>(), // Map of itemId to all images for that item
    loadingItems: new Set<number>(), // Track which items we're currently loading images for
  }),

  actions: {
    async fetchImages() {
      this.images = await imageService.getImage()
    },

    async getImageById(id: number) {
      const image = this.images.find((image) => image.id === id)
      if (image) {
        return image
      } else {
        throw new Error(`Image with id ${id} not found`)
      }
    },

    getImageByItemId(itemId: number) {
      // First try to find it in our existing array (for backward compatibility)
      const existingImage = this.images.find((image) => image.item?.id === itemId)
      if (existingImage) {
        return existingImage
      }

      // If we don't have it cached, try to fetch it (but don't wait)
      if (!this.loadingItems.has(itemId)) {
        this.loadingItems.add(itemId)

        // Fetch primary image and add it to our cache
        imageService.getPrimaryImageForItem(itemId)
          .then(image => {
            if (image) {
              const exists = this.images.some(img => img.id === image.id)
              if (!exists) {
                this.images.push(image)
              }
            }
            this.loadingItems.delete(itemId)
          })
          .catch(error => {
            console.error('Error fetching primary image:', error)
            this.loadingItems.delete(itemId)
          })
      }

      // Return what we have for now (which might be undefined)
      return existingImage
    },

    // Get all images for a specific item
    async getAllImagesForItem(itemId: number): Promise<Image[]> {
      // Return cached images if we have them
      if (this.itemImagesCollection.has(itemId)) {
        return this.itemImagesCollection.get(itemId) || []
      }

      // If not already loading, fetch them
      if (!this.loadingItems.has(itemId)) {
        this.loadingItems.add(itemId)
        try {
          const images = await imageService.getAllImagesForItem(itemId)
          if (images && images.length > 0) {
            // Store in our collection
            this.itemImagesCollection.set(itemId, images)

            // Also add any new images to our main array
            for (const image of images) {
              const exists = this.images.some(img => img.id === image.id)
              if (!exists) {
                this.images.push(image)
              }
            }
          }

          this.loadingItems.delete(itemId)
          return images
        } catch (error) {
          console.error('Error fetching all images for item:', error)
          this.loadingItems.delete(itemId)
          return []
        }
      }

      return []
    },

    // Set an image as the primary one for an item
    async setImageAsPrimary(imageId: number, itemId: number): Promise<boolean> {
      try {
        const success = await imageService.setImageAsPrimary(imageId, itemId)
        if (success) {
          // Update the local cache
          if (this.itemImagesCollection.has(itemId)) {
            const images = this.itemImagesCollection.get(itemId) || []
            this.itemImagesCollection.set(
              itemId,
              images.map(img => ({
                ...img,
                primary: img.id === imageId
              }))
            )
          }

          // Also update any matching images in the main images array
          this.images = this.images.map(img => {
            if (img.item?.id === itemId) {
              return {
                ...img,
                primary: img.id === imageId
              }
            }
            return img
          })
        }
        return success
      } catch (error) {
        console.error('Error setting image as primary:', error)
        return false
      }
    },

    // Delete an image
    async deleteImage(imageId: number, itemId: number): Promise<boolean> {
      try {
        const success = await imageService.deleteImage(imageId)
        if (success) {
          // Remove from main array
          this.images = this.images.filter(img => img.id !== imageId)

          // Remove from item collection if we have it cached
          if (this.itemImagesCollection.has(itemId)) {
            const images = this.itemImagesCollection.get(itemId) || []
            this.itemImagesCollection.set(
              itemId,
              images.filter(img => img.id !== imageId)
            )
          }
        }
        return success
      } catch (error) {
        console.error('Error deleting image:', error)
        return false
      }
    },

    // Updated to accept FormData
    async addImage(formData: FormData) {
      console.log('store addImage with FormData:', formData)
      try {
        const addedImage = await imageService.addImage(formData)
        if (addedImage) {
          // Add to main image array
          this.images.push(addedImage)

          // If this belongs to an item we're tracking, update that collection too
          if (addedImage.item?.id) {
            const itemId = addedImage.item.id
            if (this.itemImagesCollection.has(itemId)) {
              const images = this.itemImagesCollection.get(itemId) || []
              this.itemImagesCollection.set(itemId, [...images, addedImage])
            }
          }
        }
        return addedImage
      } catch (error) {
        console.error('Error adding image:', error)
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
        console.error('Error updating profile picture:', error)
        throw error
      }
    },

    getItemImagesMap() {
      const imageMap: Record<number, string> = {}

      // Check if images is an array (which it should be)
      if (Array.isArray(this.images)) {
        this.images.forEach((image: Image) => {
          // Use type assertion for accessing url since we can't change the type
          if (image.item && image.item.id && (image as any).url) {
            imageMap[image.item.id] = (image as any).url
          }
        })
      }
      return imageMap
    },

    // Clear cached images for a specific item (useful after updates)
    clearItemImages(itemId: number) {
      this.itemImagesCollection.delete(itemId)
    },

    // Clear cached images for a specific item and reload from server
    async refreshItemImages(itemId: number) {
      // Remove the item from any cached collections
      if (this.itemImagesCollection && this.itemImagesCollection.has) {
        this.itemImagesCollection.delete(itemId);
      }

      // Reload images from server
      try {
        const images = await imageService.getAllImagesForItem(itemId);
        if (images && images.length > 0) {
          // If we have a collection map, update it
          if (this.itemImagesCollection && this.itemImagesCollection.set) {
            this.itemImagesCollection.set(itemId, images);
          }

          // Also update any existing images in the main images array
          const existingImageIds = this.images
            .filter(img => img.item?.id === itemId)
            .map(img => img.id);

          // Remove old images for this item
          this.images = this.images.filter(img => img.item?.id !== itemId);

          // Add the new images
          this.images.push(...images);
        }
        return images;
      } catch (error) {
        console.error('Error refreshing images for item:', error);
        return [];
      }
    }
  },
})
