import { defineStore } from 'pinia'
import type { Image, Item } from '@/types/types'
import { imageService } from '@/services/image/imageService.ts'

export const useImageStore = defineStore('images', {
  state: () => ({
    images: [] as Image[],
    itemImagesCollection: new Map<number, Image[]>(), // Map of itemId to all images for that item
    loadingItems: new Set<number>(), // Track which items we're currently loading images for
    failedItemRequests: new Set<number>(), // NEW: Track items with no images to prevent repeated requests
  }),

  actions: {
    async fetchImages() {
      this.images = await imageService.getImage()
    },

    getImageByItemId(itemId: number) {
      // First try to find it in our existing array (for backward compatibility)
      const existingImage = this.images.find((image) => image.item?.id === itemId)
      if (existingImage) {
        return existingImage
      }

      // Check if we already know this item has no images
      if (this.failedItemRequests.has(itemId)) {
        return null // We already know this item has no images
      }

      // If we don't have it cached, try to fetch it (but don't wait)
      if (!this.loadingItems.has(itemId)) {
        this.loadingItems.add(itemId)

        // Fetch primary image and add it to our cache
        imageService
          .getPrimaryImageForItem(itemId)
          .then((image) => {
            if (image) {
              const exists = this.images.some((img) => img.id === image.id)
              if (!exists) {
                this.images.push(image)
              }
            } else {
              // Mark this item as having no images to prevent future requests
              this.failedItemRequests.add(itemId)
            }
            this.loadingItems.delete(itemId)
          })
          .catch((error) => {
            console.error('Error fetching primary image:', error)
            // Mark this item as having no images to prevent future requests
            this.failedItemRequests.add(itemId)
            this.loadingItems.delete(itemId)
          })
      }

      // Return what we have for now (which might be undefined)
      return existingImage
    },

    async getImagesForItems(items: Item[]): Promise<void> {
      for (const item of items) {
        const images = await this.getAllImagesForItem(item.id)
        if (images && images.length > 0) {
          for (const image of images) {
            const exists = this.images.some((img) => img.id === image.id)
            if (!exists) {
              this.images.push(image)
            }
          }
        }
      }
    },

    // Get all images for a specific item
    async getAllImagesForItem(itemId: number): Promise<Image[]> {
      // Return cached images if we have them
      if (this.itemImagesCollection.has(itemId)) {
        return this.itemImagesCollection.get(itemId) || []
      }

      // If we already know this item has no images, don't bother fetching
      if (this.failedItemRequests.has(itemId)) {
        return []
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
              const exists = this.images.some((img) => img.id === image.id)
              if (!exists) {
                this.images.push(image)
              }
            }
          } else {
            // Mark this item as having no images
            this.failedItemRequests.add(itemId)
          }

          this.loadingItems.delete(itemId)
          return images
        } catch (error) {
          console.error('Error fetching all images for item:', error)
          // Mark this item as having no images to prevent future requests
          this.failedItemRequests.add(itemId)
          this.loadingItems.delete(itemId)
          return []
        }
      }

      return []
    },

    // When an image is successfully added to an item, remove it from the failed requests set
    clearFailedRequest(itemId: number) {
      this.failedItemRequests.delete(itemId)
    },

    // Reset the failed requests tracking (e.g., after a certain time period)
    resetFailedRequests() {
      this.failedItemRequests.clear()
    },

    // Rest of the methods remain the same...
    // Set an image as the primary one for an item
    async setImageAsPrimary(imageId: number, itemId: number): Promise<boolean> {
      // When an image is successfully set as primary, make sure to clear any failed request state
      this.clearFailedRequest(itemId)

      try {
        const success = await imageService.setImageAsPrimary(imageId, itemId)
        if (success) {
          // Update the local cache
          if (this.itemImagesCollection.has(itemId)) {
            const images = this.itemImagesCollection.get(itemId) || []
            this.itemImagesCollection.set(
              itemId,
              images.map((img) => ({
                ...img,
                primary: img.id === imageId,
              })),
            )
          }

          // Also update any matching images in the main images array
          this.images = this.images.map((img) => {
            if (img.item?.id === itemId) {
              return {
                ...img,
                primary: img.id === imageId,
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
          this.images = this.images.filter((img) => img.id !== imageId)

          // Remove from item collection if we have it cached
          if (this.itemImagesCollection.has(itemId)) {
            const images = this.itemImagesCollection.get(itemId) || []
            const updatedImages = images.filter((img) => img.id !== imageId)

            if (updatedImages.length === 0) {
              // If no images left, mark as failed
              this.failedItemRequests.add(itemId)
              this.itemImagesCollection.delete(itemId)
            } else {
              this.itemImagesCollection.set(itemId, updatedImages)
            }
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
          // Item now has at least one image, so clear failed request
          if (addedImage.item?.id) {
            this.clearFailedRequest(addedImage.item.id)
          }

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
        const response = await imageService.updateProfilePicture(formData)

        // If response is a complex object with data property
        if (response && typeof response === 'object' && response) {
          return response
        }

        // If response is just a string file path or other simple value
        return response
      } catch (error) {
        console.error('Error updating profile picture:', error)
        throw error
      }
    },
    // Clear cached images for a specific item and reload from server
    async refreshItemImages(itemId: number) {
      // Remove the item from any cached collections
      if (this.itemImagesCollection instanceof Map) {
        this.itemImagesCollection.delete(itemId)
      }

      // Reload images from server
      try {
        const images = await imageService.getAllImagesForItem(itemId)
        if (images && images.length > 0) {
          // If we have a collection map, update it
          if (this.itemImagesCollection && this.itemImagesCollection.set) {
            this.itemImagesCollection.set(itemId, images)
          }

          // Also update any existing images in the main images array
          const existingImageIds = this.images
            .filter((img) => img.item?.id === itemId)
            .map((img) => img.id)

          // Remove old images for this item
          this.images = this.images.filter((img) => img.item?.id !== itemId)

          // Add the new images
          this.images.push(...images)
        }
        return images
      } catch (error) {
        console.error('Error refreshing images for item:', error)
        return []
      }
    },
  },
})
