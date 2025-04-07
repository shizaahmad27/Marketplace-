<script setup lang="ts">
import {computed, onMounted, ref} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {useItemStore} from '@/stores/itemStore'
import {useImageStore} from '@/stores/imageStore'
import {useAuthStore} from '@/stores/auth'
import {useUserStore} from '@/stores/userStore'
import {archivedItemService} from '@/services/item/archivedItemService'
import EditItemComponent from '@/components/userProfile/EditItemComponent.vue'
import {itemService} from '@/services/item/itemService'
import {Item, ItemProps} from '@/types/types'
import ItemCollection from '@/components/ItemCollection.vue'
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
const isBookmarked = ref<boolean>(false)
const isBookmarkLoading = ref<boolean>(false)

const itemId = computed(() => Number(route.params.id))
const isLoading = ref<boolean>(false)
const imageGalleryRef = ref<InstanceType<typeof ItemImageGallery> | null>(null);
const items = ref<Item[]>([]);

// Add this function
const toggleBookmark = async () => {
  if (!authStore.isAuthenticated || !item.value) return

  isBookmarkLoading.value = true

  try {
    if (isBookmarked.value) {
      await itemStore.removeBookmark(itemId.value)
    } else {
      await itemStore.addBookmark(itemId.value)
    }

    // Update local state
    isBookmarked.value = !isBookmarked.value
  } catch (error) {
    console.error('Failed to toggle bookmark:', error)
  } finally {
    isBookmarkLoading.value = false
  }
}

const handleReserve = async () => {
  console.log('Toggling reservation for item:', itemId.value);
  if (!item.value) return;

  try {
    if (item.value.status === 'RESERVED') {
      // Unreserve the item
      await itemStore.unreserveItem(item.value.id);

      // Explicitly force a refresh of the item
      const updatedItem = await itemService.getItemById(itemId.value);

      // Make sure we actually got an item back with the correct status
      console.log('Updated item after unreserve:', updatedItem);

      // Instead of relying on the store, directly update the item
      // This ensures the UI will reflect the current state
      if (updatedItem) {
        // Force update of the item in the store
        const index = itemStore.items.findIndex(i => i.id === itemId.value);
        if (index !== -1) {
          itemStore.items[index] = updatedItem;
        } else {
          itemStore.items.push(updatedItem);
        }
      }
    } else {
      // Reserve the item
      await itemStore.reserveItem(item.value.id);

      // Similar refresh for reserving
      const updatedItem = await itemService.getItemById(itemId.value);
      console.log('Updated item after reserve:', updatedItem);

      if (updatedItem) {
        const index = itemStore.items.findIndex(i => i.id === itemId.value);
        if (index !== -1) {
          itemStore.items[index] = updatedItem;
        } else {
          itemStore.items.push(updatedItem);
        }
      }
    }
  } catch (error) {
    console.error('Error toggling reservation:', error);
  }
}

const openEditModal = (item: Item | null) => {
  currentItem.value = item
  showEditModal.value = true
}

// Close the edit modal and reset error message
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

const unarchiveItem = async () => {
  if (!item.value) return

  try {
    // Call the itemStore method
    await itemStore.unarchiveItem(item.value.id)

    // Refresh item data after unarchiving
    if (itemId.value) {
      await itemStore.getItemById(itemId.value)
    }

    // Optional: You could add a toast notification here
    // to inform the user of successful unarchiving
  } catch (error) {
    console.error('Error unarchiving item:', error)
    // Optional: You could add error handling UI here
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
    if (imageChanges.newPrimaryId && !imageChanges.tempImages.some((img: any) => img.id === imageChanges.newPrimaryId)) {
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

const getRecommendations = async () => {
  if (userStore.user) {
    return await itemStore.getRecommendedItems(itemId.value)
  }
}

// Check if current user is the reserver of this item
const isUserReserver = computed(() => {
  if (!item.value || !userStore.user) return false;

  // Check the reserver property if it exists
  if (item.value.reserver && item.value.reserver.id) {
    return item.value.reserver.id === userStore.user.id;
  }

  // Alternative check if reserved_by field exists
  if (item.value.reserved_by) {
    return item.value.reserved_by === userStore.user.id;
  }

  return false;
});

// Update the showActionButtons computed property
const showActionButtons = computed(() => {
  return !isSoldItem.value && !isBoughtItem.value;
});

const contactSeller = async () => {
  if (!item.value) return

  const sellerId = item.value.seller.id

  await router.push({
    path: '/message',
    query: {
      userId: sellerId,
      itemId: itemId.value.toString(),
    },
  })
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

// Add these computed properties to your script setup
const isSoldItem = computed(() => {
  return item.value?.status === 'SOLD' && isCurrentUserOwner.value
})

const isBoughtItem = computed(() => {
  // Check if current user is the buyer
  if (!item.value || !userStore.user) return false

  // Assuming there's a buyer property on SOLD items
  // You might need to adjust this based on your data structure
  return item.value.status === 'SOLD' && item.value.buyer?.id === userStore.user.id
})

const showActionButtons = computed(() => {
  return !isSoldItem.value && !isBoughtItem.value
})

const buyerName = computed(() => {
  if (!item.value?.buyer) return 'Someone'
  return item.value.buyer.username || 'A user'
})

onMounted(async () => {
  const recommendations = await getRecommendations()
  items.value = recommendations || [] // Ensure items.value is always an array

  if (itemStore.items.length === 0) {
    await itemStore.fetchItems()
  }

  if (authStore.isAuthenticated && itemId.value) {
    try {
      isLoading.value = true
      isBookmarked.value = await itemStore.isItemBookmarked(itemId.value)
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

        <div v-if="item.status === 'SOLD' && !isCurrentUserOwner" class="status-banner sold">
          <i class="fas fa-times-circle"></i>
          <span>This item has been sold</span>
        </div>

        <div v-else-if="item.status === 'RESERVED' && !isCurrentUserOwner && !isUserReserver" class="status-banner reserved">
          <i class="fas fa-clock"></i>
          <span>This item is currently reserved by another user</span>
        </div>

        <div v-else-if="item.status === 'RESERVED' && isUserReserver" class="status-banner reserved-by-you">
          <i class="fas fa-calendar-check"></i>
          <span>You have reserved this item</span>
        </div>

        <!-- Item Details -->
        <h1 class="item-title">{{ displayItem?.name }}</h1>
        <p class="item-price">{{ displayItem?.price }}kr</p>

        <div class="item-metadata">
          <p class="item-location">
            <i class="fas fa-map-marker-alt location-icon"></i> {{ displayItem?.location.city }}
          </p>
          <p class="item-category"><span class="label">Category:</span> {{ displayItem?.category.name }}</p>
        </div>

        <!-- Transaction Status Indicators -->
        <div v-if="isSoldItem" class="transaction-status sold">
          <i class="fas fa-check-circle"></i>
          <span>{{ buyerName }} has bought this item from you</span>
        </div>

        <div v-if="isBoughtItem" class="transaction-status bought">
          <i class="fas fa-shopping-bag"></i>
          <span>You have bought this item</span>
        </div>

        <div class="description-container">
          <p class="brief-description">{{ displayItem?.briefDescription || 'No description available' }}</p>
          <div class="description-divider"></div>
          <p class="full-description">{{ displayItem?.fullDescription || 'No description available' }}</p>
        </div>

        <!-- Action Buttons -->
        <!-- Update the action buttons section of ItemView.vue -->
        <div v-if="showActionButtons" class="button-container">
          <template v-if="isCurrentUserOwner">
            <!-- Owner actions - unchanged -->
            <div class="button-grid">
              <button class="btn btn-edit" @click="editItem">
                <i class="fas fa-edit"></i> Edit
              </button>
              <button
                v-if="isCurrentUserOwner && !item.archived"
                class="action-button btn-archive"
                @click="archiveItem"
              >
                <i class="fas fa-archive"></i> Archive
              </button>

              <button
                v-if="isCurrentUserOwner && item.archived"
                class="action-button btn-archive"
                @click="unarchiveItem"
              >
                <i class="fas fa-box-open"></i> Unarchive
              </button>
              <button class="btn btn-delete" @click="deleteItem">
                <i class="fas fa-trash"></i> Delete
              </button>
            </div>
          </template>
          <template v-else>
            <!-- Non-owner actions -->
            <button
              class="btn"
              :class="[
        'btn-primary',
        (item.status === 'SOLD' || (item.status === 'RESERVED' && !isUserReserver)) ? 'btn-disabled' : ''
      ]"
              @click="buyItem(itemId)"
              :disabled="item.status === 'SOLD' || (item.status === 'RESERVED' && !isUserReserver)"
            >
              <i class="fas fa-shopping-cart"></i>
              {{ item.status === 'SOLD' ? 'Item Sold' :
              (item.status === 'RESERVED' && !isUserReserver) ? 'Item Reserved' : 'Buy Now' }}
            </button>

            <div class="button-grid">
              <button class="btn btn-secondary" @click="contactSeller">
                <i class="fas fa-comment-dots"></i> Message
              </button>

              <button
                class="btn"
                :class="isBookmarked ? 'btn-bookmarked' : 'btn-secondary'"
                @click.prevent="toggleBookmark"
                :disabled="isBookmarkLoading"
              >
                <i :class="isBookmarked ? 'fas fa-bookmark' : 'far fa-bookmark'"></i>
                {{ isBookmarked ? 'Bookmarked' : 'Bookmark' }}
              </button>

              <button
                class="btn"
                :class="item.status === 'RESERVED' ? (isUserReserver ? 'btn-reserved' : 'btn-secondary btn-disabled') : 'btn-secondary'"
                @click="handleReserve"
                :disabled="item.status === 'SOLD' || (item.status === 'RESERVED' && !isUserReserver)"
              >
                <i
                  class="fas"
                  :class="item.status === 'RESERVED' ? 'fa-calendar-times' : 'fa-calendar-check'"
                ></i>
                {{ item.status === 'RESERVED' ? (isUserReserver ? 'Unreserve' : 'Reserved') : 'Reserve' }}
              </button>
            </div>
          </template>
        </div>

      </div>
    </div>

    <!-- Recommended Items Section -->
    <div class="recommendations-section">
      <div class="section-header">
        <h2 class="section-title">More like this</h2>
        <div class="section-divider"></div>
      </div>
      <ItemCollection :items="items" />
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
.transaction-status {
  display: flex;
  align-items: center;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
  font-size: 16px;
  font-weight: 600;
}

.transaction-status i {
  margin-right: 10px;
  font-size: 20px;
}

.sold {
  background-color: #f0fff4;
  color: #38a169;
  border: 1px solid #c6f6d5;
}

.bought {
  background-color: #ebf8ff;
  color: #3182ce;
  border: 1px solid #bee3f8;
}

.item-view-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px 20px 60px;
  font-family: 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  color: #333;
}

.item-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 40px;
  margin-top: 20px;
  margin-bottom: 60px;
}

@media (min-width: 768px) {
  .item-layout {
    grid-template-columns: 3fr 2fr;
  }
}

.image-gallery {
  background-color: #f8f9fa;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: box-shadow 0.3s ease;
}

.image-gallery:hover {
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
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
  margin: 6px 0 0;
}

.item-metadata {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-top: 4px;
}

.item-location,
.item-category {
  font-size: 15px;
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
  padding: 24px;
  border: 1px solid #eaeaea;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.03);
  transition: all 0.2s ease;
}

.description-container:hover {
  border-color: #d0d0d0;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.06);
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
  white-space: pre-line;
}

/* Button Container and Grid Layout */
.button-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 12px;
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

/* Add this to your style section */
.btn-bookmarked {
  background-color: #fef3c7;
  color: #d97706;
  border: 1px solid #fbbf24;
}

.btn-bookmarked:hover {
  background-color: #fde68a;
  color: #b45309;
}

/* Reserved Button */
.btn-reserved {
  background-color: #ede9fe;
  color: #6d28d9;
  border: 1px solid #c4b5fd;
}

.btn-reserved:hover {
  background-color: #ddd6fe;
  color: #5b21b6;
}

/* Primary Button - Buy Now */
.btn-primary {
  background-color: #2b6cb0;
  color: white;
  box-shadow: 0 4px 6px rgba(43, 108, 176, 0.2);
  height: 50px;
  font-size: 17px;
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

/* Recommendations Section Styling */
.recommendations-section {
  margin-top: 60px;
}

.section-header {
  margin-bottom: 28px;
  position: relative;
}

.section-title {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 14px 0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.section-divider {
  width: 60px;
  height: 4px;
  background-color: #2b6cb0;
  margin-bottom: 24px;
  border-radius: 2px;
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
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

/* Media queries for responsive design */
@media (max-width: 767px) {
  .section-title {
    font-size: 22px;
  }

  .item-title {
    font-size: 28px;
  }

  .item-price {
    font-size: 24px;
  }
}
/* Status Banners */
.status-banner {
  display: flex;
  align-items: center;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.status-banner i {
  margin-right: 12px;
  font-size: 20px;
}

.status-banner.sold {
  background-color: #ffe5e5;
  color: #e53e3e;
  border: 1px solid #feb2b2;
}

.status-banner.reserved {
  background-color: #fff9e6;
  color: #d97706;
  border: 1px solid #fbd38d;
}

.status-banner.reserved-by-you {
  background-color: #e6f7ff;
  color: #0366d6;
  border: 1px solid #bae3ff;
}

/* Disabled button styles */
.btn-disabled {
  opacity: 0.6;
  cursor: not-allowed;
  background-color: #a0aec0 !important;
  box-shadow: none !important;
}

.btn-disabled:hover {
  transform: none !important;
  box-shadow: none !important;
}
</style>
