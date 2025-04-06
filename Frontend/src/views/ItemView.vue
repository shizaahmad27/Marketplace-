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

const router = useRouter()
const authStore = useAuthStore()
const userStore = useUserStore()
const route = useRoute()
const itemStore = useItemStore()
const imageStore = useImageStore()

const showEditModal = ref<boolean>(false)
// Keep currentItem as Item type
const currentItem = ref<Item | null>(null)
// Add a new ref for the converted ItemProps version
const currentItemProps = ref<ItemProps | null>(null)
const errorMessage = ref<string>('')

const itemId = computed(() => Number(route.params.id))
const isBookmarked = ref<boolean>(false)
console.log(isBookmarked)
const bookmarkId = ref<number | null>(null)
const isLoading = ref<boolean>(false)

const openEditModal = (item: Item | null) => {
  currentItem.value = item
  showEditModal.value = true
}

const closeEditModal = () => {
  showEditModal.value = false
  errorMessage.value = ''
}

const item = computed(() => itemStore.getItemById(itemId.value))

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

const goToItem = (id: number) => {
  router.push(`/item/${id}`)
}

const buyItem = (id: number) => {
  router.push(`/payment/${id}`)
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

// Update this function in your script section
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
    await router.push('/user/posts')
  } catch (error) {
    console.error('Error deleting item:', error)
  }
}

// Convert ItemProps to Partial<Item> for the update operation
const convertToPartialItem = (itemProps: ItemProps): Partial<Item> => {
  return {
    id: itemProps.id,
    name: itemProps.name,
    briefDescription: itemProps.briefDescription,
    fullDescription: itemProps.fullDescription,
    price: typeof itemProps.price === 'string' ? parseFloat(itemProps.price) : itemProps.price,
    category: {
      id: itemProps.categoryId,
      name: item.value?.category.name || '', // Use current item's category name if available
    },
    // Other fields from Item are optional in Partial<Item>
  }
}

const handleItemUpdate = async (updatedItem: ItemProps) => {
  try {
    // Convert the ItemProps to Partial<Item> before passing to updateItem
    const partialItem = convertToPartialItem(updatedItem)
    await itemService.updateItem(itemId.value, partialItem)
    console.log('Item updated successfully' + itemId.value)
    await itemStore.getItemById(itemId.value)
    showEditModal.value = false
  } catch (error: unknown) {
    const errorMsg = error instanceof Error ? error.message : 'Failed to update item'
    console.error('Error updating item:', error)
    errorMessage.value = errorMsg
  }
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

const toggleBookmark = async () => {
  try {
    isLoading.value = true
    console.log('Toggle bookmark for item:', itemId.value)

    if (isBookmarked.value === true) {
      // Remove bookmark
      if (bookmarkId.value) {
        console.log('Removing bookmark with ID:', bookmarkId.value)
        await bookmarkService.unbookmarkItem(bookmarkId.value)
        isBookmarked.value = false
        bookmarkId.value = null

        // Update localStorage to reflect the unbookmarked state
        saveBookmarkStateToLocalStorage(itemId.value, false, null)
      }
    } else {
      // Add bookmark
      console.log('Adding bookmark for item:', itemId.value)
      // Check if userId is in localStorage
      const storedUserId = localStorage.getItem('userId')
      console.log('User ID from localStorage:', storedUserId)

      // Use user ID from store if available, otherwise fallback to localStorage
      const userId = userStore.user?.id || (storedUserId ? parseInt(storedUserId) : null)

      if (!userId) {
        throw new Error('User ID not available. Please log in again.')
      }

      console.log('Using user ID for bookmark:', userId)
      bookmarkId.value = await bookmarkService.bookmarkItem(itemId.value)
      isBookmarked.value = true

      // Save the bookmark state to localStorage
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
const imageDetails = computed(() => {
  if (!item.value) return { itemId: undefined, imageUrl: '/placeholder-image.jpg' }

  const image = imageStore.getImageByItemId(item.value.id) as any
  const imageUrl = image ? `data:${image.fileType};base64,${image.data}` : '/placeholder-image.jpg'

  return {
    itemId: item.value.id,
    imageUrl: imageUrl,
  }
})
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
        console.log('Retrieved bookmark state from localStorage:', isBookmarked.value)
      }

      // Then verify with the server (source of truth)
      const serverBookmarkStatus = await bookmarkService.checkBookmarkStatus(itemId.value)
      console.log('Server says item is bookmarked:', serverBookmarkStatus)

      // If there's a mismatch or no localStorage data, update from server
      if (isBookmarked.value !== serverBookmarkStatus) {
        isBookmarked.value = serverBookmarkStatus

        // If it's bookmarked according to server, we should also fetch the bookmarkId
        if (serverBookmarkStatus) {
          const userBookmarks = await bookmarkService.getCurrentUserBookmarks(
            userStore.user?.id || 0,
          )

          console.log('User bookmarks:', userBookmarks)
          const bookmark = userBookmarks.find((b) => b.item?.id === itemId.value)
          if (bookmark) {
            bookmarkId.value = bookmark.id
            console.log('Found bookmark ID:', bookmarkId.value)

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
        <!-- Display the image for the item -->
        <img :src="imageDetails.imageUrl" :alt="item.name" class="item-image" />
      </div>

      <div class="item-details">
        <!-- Item Details -->
        <h1 class="item-title">{{ item.name }}</h1>
        <p class="item-price">{{ item.price }}kr</p>
        <p class="item-location">
          <i class="fas fa-map-marker-alt location-icon"></i> {{ item.location.city }}
        </p>
        <p class="item-category"><span class="label">Category:</span> {{ item.category.name }}</p>

        <div class="description-container">
          <p class="brief-description">{{ item.briefDescription || 'No description available' }}</p>
          <p class="full-description">{{ item.fullDescription || 'No description available' }}</p>
        </div>

        <!-- Action Buttons -->
        <div class="buttons">
          <template v-if="isCurrentUserOwner">
            <!-- Owner actions -->
            <button class="archive-button" @click="archiveItem">
              <i class="fas fa-archive"></i> Archive
            </button>
            <button class="edit-button" @click="editItem"><i class="fas fa-edit"></i> Edit</button>
            <button class="delete-button" @click="deleteItem">
              <i class="fas fa-trash"></i> Delete
            </button>
          </template>
          <template v-else-if="!isCurrentUserOwner">
            <!-- Non-owner actions -->
            <button class="buy-button" @click="buyItem(itemId)"><i class="fas fa-shopping-cart"></i> Buy Now</button>
            <button class="message-button" @click="contactSeller">
              <i class="fas fa-comment-dots"></i> Message Seller
            </button>
            <button @click="toggleBookmark"><i class="fas fa-bookmark"></i> Bookmark</button>
          </template>
        </div>
      </div>
    </div>
  </div>

  <div v-else class="loading-container">
    <div class="loading-spinner"></div>
    <p>Loading item...</p>
  </div>

  <!-- Add this to the template -->
  <EditItemComponent
    v-if="showEditModal && currentItemProps"
    :initialItem="currentItemProps"
    :errorMessage="errorMessage"
    @handleSubmit="handleItemUpdate"
    @cancel="closeEditModal"
  />
</template>

<style scoped>
.item-view-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px;
  font-family: 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.item-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 30px;
}

@media (min-width: 768px) {
  .item-layout {
    grid-template-columns: 3fr 2fr;
  }
}

.image-gallery {
  background-color: #f8f8f8;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  height: 400px;
}

.item-image {
  max-height: 100%;
  max-width: 100%;
  object-fit: contain;
  border-radius: 8px;
}

.item-details {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.item-title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.item-price {
  font-size: 24px;
  font-weight: 700;
  color: #2b6cb0;
  margin: 0;
}

.item-location {
  font-size: 16px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0;
}

.location-icon {
  color: #2b6cb0;
}

.item-category {
  font-size: 16px;
  margin: 0;
  color: #444;
}

.label {
  font-weight: 600;
}

.description-container {
  background-color: #f9f9f9;
  border-radius: 8px;
  padding: 16px;
  border: 1px solid #eaeaea;
}

.brief-description {
  font-size: 18px;
  font-weight: 500;
  margin: 0 0 12px 0;
  color: #333;
}

.full-description {
  font-size: 15px;
  line-height: 1.6;
  margin: 0;
  color: #555;
}

.buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 10px;
}

.buy-button,
.message-button,
.bookmark-button {
  padding: 12px 20px;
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
}

.buy-button {
  background-color: #2b6cb0;
  color: white;
  flex-grow: 1;
}

.buy-button:hover {
  background-color: #1e4e8c;
}

.message-button {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #ddd;
  flex-grow: 1;
}

.message-button:hover {
  background-color: #e0e0e0;
}

.bookmark-button {
  background-color: #f0f0f0;
  color: #333;
  border: 1px solid #ddd;
}

.bookmark-button:hover {
  background-color: #e0e0e0;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 300px;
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
  margin-bottom: 12px;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}
</style>
