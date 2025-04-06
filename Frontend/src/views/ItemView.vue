<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useItemStore } from '@/stores/itemStore'
import { useImageStore } from '@/stores/imageStore'
import { useAuthStore } from '@/stores/auth'
import { useUserStore } from '@/stores/userStore'
import { bookmarkService } from '@/services/bookmark/bookmarkService'
import { archivedItemService } from '@/services/item/archivedItemService'
import EditItemComponent from '@/components/userProfile/EditItemComponent.vue'
import { itemService } from '@/services/item/itemService'
import { Item, ItemProps } from '@/types/types'
import ItemImageGallery from '@/components/item/ItemImageGallery.vue'

const router = useRouter()
const authStore = useAuthStore()
const userStore = useUserStore()
const route = useRoute()
const itemStore = useItemStore()
const imageStore = useImageStore()

const showEditModal = ref<boolean>(false)
const currentItem = ref<Item | null>(null)
const currentItemProps = ref<ItemProps | null>(null)
const errorMessage = ref<string>('')

const itemId = computed(() => Number(route.params.id))
const isBookmarked = ref<boolean>(false)
const bookmarkId = ref<number | null>(null)
const isLoading = ref<boolean>(false)
const imageGalleryRef = ref(null);

// Check if current user is the owner of this item
const isCurrentUserOwner = computed(() => {
  if (!item.value) return false

  // Try to get user ID from userStore first
  const userId =
    userStore.user?.id ||
    // Fallback to localStorage if store doesn't have it
    (localStorage.getItem('userId') ? parseInt(localStorage.getItem('userId')!) : null)

  if (!userId) return false

  return userId === item.value.seller.id
})

const item = computed(() => itemStore.getItemById(itemId.value))

const goToItem = (id: number) => {
  router.push(`/item/${id}`)
}

const buyItem = (id: number) => {
  router.push(`/payment/${id}`)
}

const displayItem = computed(() => {
  if (currentItem.value) {
    return currentItem.value;
  }
  return itemStore.getItemById(itemId.value);
});

const convertToPartialItem = (itemProps: ItemProps): Partial<Item> => {
  return {
    id: itemProps.id,
    name: itemProps.name,
    briefDescription: itemProps.briefDescription,
    fullDescription: itemProps.fullDescription,
    price: typeof itemProps.price === 'string' ? parseFloat(itemProps.price) : itemProps.price,
    category: {
      id: itemProps.categoryId,
      name: item.value?.category.name || '',
    },
  }
}

// Owner actions
const archiveItem = async () => {
  try {
    console.log('Archiving item:', itemId.value)
    await archivedItemService.archiveItem(itemId.value)
    alert('Item archived successfully')
    // Optionally redirect or refresh
  } catch (error) {
    console.error('Error archiving item:', error)
  }
}

const editItem = () => {
  if (item.value) {
    // Store the original Item
    currentItem.value = { ...item.value }
    // Also create a converted version for the edit form
    currentItemProps.value = convertToItemProps(item.value)
    showEditModal.value = true
  }
}

// Helper function to convert Item to ItemProps
const convertToItemProps = (item: Item): ItemProps => {
  return {
    id: item.id,
    name: item.name,
    briefDescription: item.briefDescription,
    fullDescription: item.fullDescription,
    price: item.price,
    categoryId: item.category.id,
  }
}

const deleteItem = async () => {
  if (!confirm('Are you sure you want to delete this item?')) return

  try {
    await itemStore.deleteItem(itemId.value)
    alert('Item deleted successfully')
    router.push('/user/posts')
  } catch (error) {
    console.error('Error deleting item:', error)
  }
}

const handleItemUpdate = async (updatedItem: ItemProps) => {
  try {
    // Convert the ItemProps to Partial<Item> before passing to updateItem
    const partialItem = convertToPartialItem(updatedItem);
    await itemService.updateItem(itemId.value, partialItem);
    console.log('Item updated successfully with ID:' + itemId.value);

    // Update local state immediately for a responsive UI
    if (currentItem.value) {
      const updatedLocalItem = JSON.parse(JSON.stringify(currentItem.value));

      // Update specific fields
      updatedLocalItem.name = updatedItem.name;
      updatedLocalItem.briefDescription = updatedItem.briefDescription;
      updatedLocalItem.fullDescription = updatedItem.fullDescription;
      updatedLocalItem.price = updatedItem.price;
      updatedLocalItem.category = {
        ...updatedLocalItem.category,
        id: updatedItem.categoryId
      };

      // Update the reactive reference
      currentItem.value = updatedLocalItem;
    }

    // Refresh the global item data in the store
    await itemStore.fetchItemById(itemId.value);

    // Close edit modal after successful update
    closeEditModal();
  } catch (error: unknown) {
    const errorMsg = error instanceof Error ? error.message : 'Failed to update item';
    console.error('Error updating item:', error);
    errorMessage.value = errorMsg;
    // Keep modal open to show the error
  }
};

const handleImagesUpdated = async (imageChanges: any) => {
  if (!item.value || !item.value.id) return;

  try {
    const itemId = item.value.id;

    // 1. Process temporary images (uploads)
    for (const tempImg of imageChanges.tempImages) {
      if (tempImg.file) {
        const formData = new FormData();
        formData.append('image', tempImg.file);
        formData.append('item', String(itemId));
        formData.append('primary', String(tempImg.primary));

        await imageStore.addImage(formData);
      }
    }

    // 2. Process deleted images
    for (const deletedId of imageChanges.deletedIds) {
      await imageStore.deleteImage(deletedId, itemId);
    }

    // 3. Update primary image if needed
    if (imageChanges.newPrimaryId && !imageChanges.tempImages.some(img => img.id === imageChanges.newPrimaryId)) {
      await imageStore.setImageAsPrimary(imageChanges.newPrimaryId, itemId);
    }

    // 4. Finally, refresh the images in the store and reload the gallery
    await imageStore.refreshItemImages(itemId);

    if (imageGalleryRef.value) {
      imageGalleryRef.value.reloadImages();
    }
  } catch (error) {
    console.error('Error processing image changes:', error);
  }
};

// Close the edit modal and reset error message
const closeEditModal = () => {
  showEditModal.value = false
  errorMessage.value = ''
}

const contactSeller = async () => {
  if (!item.value) return

  const sellerId = item.value.seller.id

  router.push({
    path: '/message',
    query: {
      userId: sellerId,
      itemId: itemId.value.toString(),
    },
  })
}

const reserveItem = async () => {
  try {
    console.log('Reserving item:', itemId.value)
    await itemStore.reserveItem(itemId.value)
  } catch (error) {
    console.error('Error reserving item:', error)
  }
}

const toggleBookmark = async () => {
  try {
    isLoading.value = true
    console.log('Toggle bookmark for item:', itemId.value)

    if (isBookmarked.value === true) {
      // Remove bookmark
      if (bookmarkId.value) {
        await bookmarkService.unbookmarkItem(bookmarkId.value)
        isBookmarked.value = false
        bookmarkId.value = null
        saveBookmarkStateToLocalStorage(itemId.value, false, null)
      }
    } else {
      // Add bookmark
      const storedUserId = localStorage.getItem('userId')
      const userId = userStore.user?.id || (storedUserId ? parseInt(storedUserId) : null)

      if (!userId) {
        throw new Error('User ID not available. Please log in again.')
      }

      bookmarkId.value = await bookmarkService.bookmarkItem(itemId.value)
      isBookmarked.value = true
      saveBookmarkStateToLocalStorage(itemId.value, true, bookmarkId.value)
    }
  } catch (error) {
    console.error('Error toggling bookmark:', error)
    // Show error message to user
  } finally {
    isLoading.value = false
  }
}

// Helper function to save bookmark state to localStorage
const saveBookmarkStateToLocalStorage = (
  itemId: number,
  isBookmarked: boolean,
  bookmarkId: number | null,
) => {
  if (!authStore.isAuthenticated) return

  // Get existing bookmarks from localStorage
  const bookmarksString = localStorage.getItem('userBookmarks') || '{}'
  const bookmarks = JSON.parse(bookmarksString)

  // Convert number to string for object key
  const itemIdKey = itemId.toString()

  // Update the specific item's bookmark state
  if (isBookmarked) {
    bookmarks[itemIdKey] = { isBookmarked, bookmarkId }
  } else {
    // Remove the bookmark entry if it's unbookmarked
    delete bookmarks[itemIdKey]
  }

  // Save back to localStorage
  localStorage.setItem('userBookmarks', JSON.stringify(bookmarks))
}

// Modified onMounted to check both API and localStorage
onMounted(async () => {
  if (authStore.isAuthenticated && itemId.value) {
    try {
      isLoading.value = true

      // First check localStorage for faster initial state
      const bookmarksString = localStorage.getItem('userBookmarks') || '{}'
      const bookmarks = JSON.parse(bookmarksString)
      const savedBookmark = bookmarks[itemId.value.toString()]

      if (savedBookmark) {
        isBookmarked.value = savedBookmark.isBookmarked
        bookmarkId.value = savedBookmark.bookmarkId
      }

      // Then verify with the server (source of truth)
      const serverBookmarkStatus = await bookmarkService.checkBookmarkStatus(itemId.value)

      // If there's a mismatch or no localStorage data, update from server
      if (isBookmarked.value !== serverBookmarkStatus) {
        isBookmarked.value = serverBookmarkStatus

        // If it's bookmarked according to server, we should also fetch the bookmarkId
        if (serverBookmarkStatus) {
          const userBookmarks = await bookmarkService.getCurrentUserBookmarks(
            userStore.user?.id || 0,
          )

          const bookmark = userBookmarks.find((b) => b.item?.id === itemId.value)
          if (bookmark) {
            bookmarkId.value = bookmark.id
            // Update localStorage with correct data from server
            saveBookmarkStateToLocalStorage(itemId.value, true, bookmark.id)
          }
        } else {
          // If server says it's not bookmarked but localStorage says it is, fix localStorage
          saveBookmarkStateToLocalStorage(itemId.value, false, null)
        }
      }
    } catch (error) {
      console.error('Error checking bookmark status:', error)
    } finally {
      isLoading.value = false
    }
  }
})
</script>

<template>
  <div v-if="item" class="item-view-container">
    <div class="item-layout">
      <div class="image-gallery">
        <ItemImageGallery
          :itemId="itemId"
          ref="imageGalleryRef"
        />
      </div>

      <div class="item-details">
        <!-- Item Details -->
        <h1 class="item-title">{{ displayItem.name }}</h1>
        <p class="item-price">{{ displayItem.price }}kr</p>

        <div class="item-metadata">
          <p class="item-location">
            <i class="fas fa-map-marker-alt location-icon"></i> {{ displayItem.location.city }}
          </p>
          <p class="item-category"><span class="label">Category:</span> {{ displayItem.category.name }}</p>
        </div>

        <div class="description-container">
          <p class="brief-description">{{ displayItem.briefDescription || 'No description available' }}</p>
          <div class="description-divider"></div>
          <p class="full-description">{{ displayItem.fullDescription || 'No description available' }}</p>
        </div>

        <!-- Action Buttons -->
        <div class="button-container">
          <template v-if="isCurrentUserOwner">
            <!-- Owner actions -->
            <div class="button-grid">
              <button class="btn btn-edit" @click="editItem">
                <i class="fas fa-edit"></i> Edit
              </button>
              <button class="btn btn-archive" @click="archiveItem">
                <i class="fas fa-archive"></i> Archive
              </button>
              <button class="btn btn-delete" @click="deleteItem">
                <i class="fas fa-trash"></i> Delete
              </button>
            </div>
          </template>
          <template v-else>
            <!-- Non-owner actions -->
            <button class="btn btn-primary" @click="buyItem(itemId)">
              <i class="fas fa-shopping-cart"></i> Buy Now
            </button>

            <div class="button-grid">
              <button class="btn btn-secondary" @click="contactSeller">
                <i class="fas fa-comment-dots"></i> Message
              </button>
              <button class="btn btn-secondary" @click="toggleBookmark">
                <i :class="['fas', isBookmarked ? 'fa-bookmark' : 'fa-bookmark']"></i>
                {{ isBookmarked ? 'Bookmarked' : 'Bookmark' }}
              </button>
              <button
                class="btn"
                :class="item.status === 'reserved' ? 'btn-reserved' : 'btn-secondary'"
                @click="reserveItem"
                :disabled="item.status === 'reserved'">
                <i class="fas" :class="item.status === 'reserved' ? 'fa-calendar-times' : 'fa-calendar-check'"></i>
                {{ item.status === 'reserved' ? 'Reserved' : 'Reserve' }}
              </button>
            </div>
          </template>
        </div>
      </div>
    </div>
  </div>

  <div v-else class="loading-container">
    <div class="loading-spinner"></div>
    <p>Loading item...</p>
  </div>

  <EditItemComponent
    v-if="showEditModal && currentItemProps"
    :initialItem="currentItemProps"
    :errorMessage="errorMessage"
    @handleSubmit="handleItemUpdate"
    @imagesUpdated="handleImagesUpdated"
    @cancel="closeEditModal"
  />
</template>

<style scoped>
.item-view-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
  font-family: 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  color: #333;
}

.item-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 40px;
  margin-top: 20px;
}

@media (min-width: 768px) {
  .item-layout {
    grid-template-columns: 3fr 2fr;
  }
}

.image-gallery {
  background-color: #f8f9fa;
  border-radius: 12px;
  padding: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.image-wrapper {
  width: 100%;
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border-radius: 8px;
  background-color: white;
}

.item-image {
  max-height: 100%;
  max-width: 100%;
  object-fit: contain;
}

.item-details {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.item-title {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
  line-height: 1.2;
}

.item-price {
  font-size: 28px;
  font-weight: 700;
  color: #2b6cb0;
  margin: 0;
}

.item-metadata {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-top: -8px;
}

.item-location, .item-category {
  font-size: 16px;
  color: #555;
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0;
}

.location-icon {
  color: #2b6cb0;
}

.label {
  font-weight: 600;
  color: #444;
}

.description-container {
  background-color: #f9f9f9;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #eaeaea;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.03);
}

.brief-description {
  font-size: 18px;
  font-weight: 500;
  margin: 0 0 12px 0;
  color: #333;
  line-height: 1.5;
}

.description-divider {
  height: 1px;
  background-color: #e0e0e0;
  margin: 16px 0;
}

.full-description {
  font-size: 16px;
  line-height: 1.7;
  margin: 0;
  color: #444;
}

/* Button Container and Grid Layout */
.button-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 8px;
}

.button-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

@media (min-width: 450px) {
  .button-grid {
    grid-template-columns: 1fr 1fr 1fr;
  }
}

/* Base Button Style */
.btn {
  padding: 14px 20px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.2s ease;
  border: none;
  text-align: center;
  outline: none;
}

/* Primary Button - Buy Now */
.btn-primary {
  background-color: #2b6cb0;
  color: white;
  box-shadow: 0 4px 6px rgba(43, 108, 176, 0.2);
  height: 50px;
  font-size: 17px;
}
/* Reserved Button */
.btn-reserved {
  background-color: #e2e8f0;
  color: #718096;
  border: 1px solid #cbd5e0;
  cursor: not-allowed;
}

.btn-reserved:hover {
  background-color: #e2e8f0;
  transform: none;
  box-shadow: none;
}
.btn-primary:hover {
  background-color: #1e4e8c;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(43, 108, 176, 0.25);
}

.btn-primary:active {
  transform: translateY(0);
  box-shadow: 0 2px 4px rgba(43, 108, 176, 0.2);
}

/* Secondary Buttons - Message, Bookmark, Reserve */
.btn-secondary {
  background-color: #f0f7ff;
  color: #2b6cb0;
  border: 1px solid #b8d3f4;
}

.btn-secondary:hover {
  background-color: #e1eeff;
  border-color: #2b6cb0;
}

.btn-secondary:active {
  background-color: #d1e3ff;
}

/* Edit Button */
.btn-edit {
  background-color: #ebf8ff;
  color: #3182ce;
  border: 1px solid #bee3f8;
}

.btn-edit:hover {
  background-color: #bee3f8;
  color: #2c5282;
}

/* Archive Button */
.btn-archive {
  background-color: #f0fff4;
  color: #38a169;
  border: 1px solid #c6f6d5;
}

.btn-archive:hover {
  background-color: #c6f6d5;
  color: #276749;
}

/* Delete Button */
.btn-delete {
  background-color: #fff5f5;
  color: #e53e3e;
  border: 1px solid #fed7d7;
}

.btn-delete:hover {
  background-color: #fed7d7;
  color: #c53030;
}

/* Loading State */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  color: #666;
  font-size: 16px;
}

.loading-spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  border-radius: 50%;
  border-top: 4px solid #2b6cb0;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
