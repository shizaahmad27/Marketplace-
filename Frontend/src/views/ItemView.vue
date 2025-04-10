<script setup lang="ts">
/**
 * ItemView.vue
 * This component manages the detail view of a single item, handling various user interactions
 * such as buying, bookmarking, rating, reserving, editing, and deleting items.
 * It provides different functionality based on whether the user is the seller, buyer, or a browser.
 */
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useItemStore } from '@/stores/itemStore'
import { useImageStore } from '@/stores/imageStore'
import { useAuthStore } from '@/stores/auth'
import { useUserStore } from '@/stores/userStore'
import { useRatingStore } from '@/stores/ratingStore'
import { archivedItemService } from '@/services/item/archivedItemService'
import EditItemComponent from '@/components/userProfile/EditItemComponent.vue'
import { itemService } from '@/services/item/itemService'
import { Item, ItemProps, Rating } from '@/types/types'
import ItemCollection from '@/components/item/ItemCollection.vue'
import ItemImageGallery from '@/components/item/ItemImageGallery.vue'
import { ratingService } from '@/services/rating/ratingService'
import RatingStars from '@/components/rating/RatingStars.vue'
import { translateText } from '@/services/translation/translationService'
import ItemReservationTimer from '@/components/item/ItemReservationTimer.vue'
import { useI18n } from 'vue-i18n'
import {
  Archive,
  ArchiveRestore,
  Bookmark,
  BookmarkCheck,
  CalendarCheck,
  CalendarX,
  CircleCheck,
  Clock,
  MapPin,
  MessageSquareMore,
  Pencil,
  ShoppingBag,
  ShoppingCart,
  Trash,
} from 'lucide-vue-next'

const { t, locale } = useI18n()
const router = useRouter()
const authStore = useAuthStore()
const userStore = useUserStore()
const route = useRoute()
const itemStore = useItemStore()
const imageStore = useImageStore()
const ratingStore = useRatingStore()
const translatedCategoryName = ref('')
const translatedName = ref('')
const translatedBriefDescription = ref('')
const translatedFullDescription = ref('')

const reservationTimeRemaining = ref<string>('')
const reservationTimerId = ref<ReturnType<typeof setInterval> | null>(null)
const TEST_MODE = ref(true)
const RESERVATION_DURATION = computed(() => TEST_MODE.value ? 30 * 1000 : 48 * 60 * 60 * 1000)


// UI state management
const showEditModal = ref<boolean>(false)
const currentItem = ref<Item | null>(null)
const currentItemProps = ref<ItemProps | null>(null)
const errorMessage = ref<string>('')
const isBookmarked = ref<boolean>(false)
const isArchived = ref<boolean>(false)
const isBookmarkLoading = ref<boolean>(false)
const hasAlreadyRated = ref(false)
const isLoading = ref<boolean>(false)
const imageGalleryRef = ref<InstanceType<typeof ItemImageGallery> | null>(null)
const items = ref<Item[]>([])

// Rating related state
const sellerRating = ref<{ averageRating: number; totalRatings: number } | null>(null)
const canRateSeller = ref(false)
const showRatingModal = ref(false)
const newRating = ref({
  score: 0,
  comment: '',
})
const userRating = ref<Rating | null>(null)

// Get the item ID from the route parameters
const itemId = computed(() => Number(route.params.id))

// Format the time remaining for display
const formatTimeRemaining = (milliseconds: number): string => {
  if (milliseconds <= 0) return '00:00:00'

  const hours = Math.floor(milliseconds / (1000 * 60 * 60))
  const minutes = Math.floor((milliseconds % (1000 * 60 * 60)) / (1000 * 60))
  const seconds = Math.floor((milliseconds % (1000 * 60)) / 1000)

  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`
}

// Start reservation timer
const startReservationTimer = () => {
  // Clear any existing timer
  if (reservationTimerId.value) {
    clearInterval(reservationTimerId.value)
  }

  // Store reservation end time in localStorage
  const endTime = Date.now() + RESERVATION_DURATION.value
  localStorage.setItem(`reservation_${itemId.value}`, endTime.toString())

  // Set up interval to update timer
  updateReservationTimer()
  reservationTimerId.value = setInterval(updateReservationTimer, 1000)
}

// Update reservation timer
const updateReservationTimer = () => {
  const endTimeStr = localStorage.getItem(`reservation_${itemId.value}`)
  if (!endTimeStr) return

  const endTime = parseInt(endTimeStr)
  const currentTime = Date.now()
  const timeRemaining = endTime - currentTime

  if (timeRemaining <= 0) {
    // Time's up, auto unreserve
    clearInterval(reservationTimerId.value!)
    reservationTimerId.value = null
    localStorage.removeItem(`reservation_${itemId.value}`)
    reservationTimeRemaining.value = '00:00:00'

    // Auto unreserve
    handleReserve()
    return
  }

  // Update the displayed time remaining
  reservationTimeRemaining.value = formatTimeRemaining(timeRemaining)
}

// Translate dynamically
const translateItemContent = async (targetLanguage: string) => {
  if (!item.value) return

  try {
    // Only translate if not in English (assuming English is the original)
    if (targetLanguage !== 'en') {
      translatedName.value = await translateText(item.value.name, targetLanguage)
      translatedBriefDescription.value = await translateText(
        item.value.briefDescription,
        targetLanguage,
      )
      translatedFullDescription.value = await translateText(
        item.value.fullDescription,
        targetLanguage,
      )

      // Add translation for category name
      if (item.value.category && item.value.category.name) {
        translatedCategoryName.value = await translateText(item.value.category.name, targetLanguage)
      }
    } else {
      // Use original content for English
      translatedName.value = item.value.name
      translatedBriefDescription.value = item.value.briefDescription
      translatedFullDescription.value = item.value.fullDescription
      translatedCategoryName.value = item.value.category?.name || ''
    }
  } catch (error) {
    console.error('Error translating item content:', error)
    // Fallback to original content
    translatedName.value = item.value.name
    translatedBriefDescription.value = item.value.briefDescription
    translatedFullDescription.value = item.value.fullDescription
    translatedCategoryName.value = item.value.category?.name || ''
  }
}
// Checks if the current user has already rated this item/seller
const checkIfAlreadyRated = async () => {
  if (!item.value || !authStore.user) {
    hasAlreadyRated.value = false
    return
  }

  try {
    if (item.value.seller.id) {
      // Force a refresh of ratings from the server for latest data
      await ratingStore.fetchSellerRatings(item.value.seller.id)

      // Check if there's a rating for this specific buyer-seller-item combination
      const sellerRatings = ratingStore.sellerRatings[item.value.seller.id] || []
      const foundRating = sellerRatings.find(
        (rating: Rating) =>
          rating.buyer.id === authStore.user?.id && rating.item.id === item.value?.id,
      )

      hasAlreadyRated.value = Boolean(foundRating)
      userRating.value = foundRating || null
    } else {
      // Fallback to direct service call if seller ID is not available
      const ratingExists = await ratingService.hasUserRatedSeller(
        authStore.user.id,
        item.value.seller.id,
        item.value.id,
      )

      hasAlreadyRated.value = ratingExists
    }
  } catch (error) {
    console.error('Error checking if user already rated:', error)
    hasAlreadyRated.value = false
  }
}

// Formats a date string into a more readable format
const formatDate = (dateString: string) => {
  if (!dateString) return 'N/A'

  const date = new Date(dateString)
  return date.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'long',
  })
}

// Submits a user rating for a seller/item
const submitRating = async () => {
  if (!item.value || !authStore.user || !newRating.value.score) return

  try {
    const ratingData = {
      score: newRating.value.score,
      comment: newRating.value.comment,
      buyer: { id: authStore.user.id },
      seller: { id: item.value.seller.id },
      item: { id: item.value.id },
    }

    await ratingStore.submitRating(ratingData)

    // Update local state
    hasAlreadyRated.value = true
    canRateSeller.value = false
    userRating.value = {
      ...ratingData,
      id: 0,
      ratingDate: new Date().toISOString(),
    } as Rating

    // Reset form and close modal
    newRating.value = { score: 0, comment: '' }
    showRatingModal.value = false

    // Refresh ratings data
    if (item.value && item.value.seller) {
      await ratingStore.fetchSellerRatings(item.value.seller.id, true)
      sellerRating.value = await ratingStore.fetchRatingSummary(item.value.seller.id)

      // Update the user rating with server data
      const sellerRatings = ratingStore.sellerRatings[item.value.seller.id] || []
      const freshRating = sellerRatings.find(
        (rating: Rating) =>
          rating.buyer.id === authStore.user?.id && rating.item.id === item.value?.id,
      )

      if (freshRating) {
        userRating.value = freshRating
      }
    }

    alert(t('messages.successRating'))
  } catch (error) {
    console.error('Error submitting rating:', error)
    alert(t('messages.errorRating'))
  }
}

// Retrieves the seller's average rating and total ratings
const fetchSellerRating = async () => {
  if (!item.value || !item.value.seller) return

  try {
    sellerRating.value = await ratingStore.fetchRatingSummary(item.value.seller.id)

    if (authStore.user) {
      await ratingStore.fetchSellerRatings(item.value.seller.id)
    }
  } catch (error) {
    console.error('Error fetching seller rating:', error)
  }
}

// Determines if the current user can rate the seller
const checkCanRateSeller = async () => {
  if (!item.value || !authStore.user) {
    canRateSeller.value = false
    return
  }

  try {
    if (hasAlreadyRated.value) {
      canRateSeller.value = false
      return
    }

    const canRate = await ratingService.canRateSeller(
      authStore.user.id,
      item.value.seller.id,
      item.value.id,
    )

    canRateSeller.value = canRate
  } catch (error) {
    console.error('Error checking if user can rate seller:', error)
    canRateSeller.value = false
  }
}

// Toggles item bookmark status for the current user
const toggleBookmark = async () => {
  if (!authStore.isAuthenticated || !item.value) return

  isBookmarkLoading.value = true

  try {
    console.log('Item ID:', itemId.value, 'Is bookmarked: ', isBookmarked.value)
    if (isBookmarked.value) {
      await itemStore.removeBookmark(itemId.value)
    } else {
      await itemStore.addBookmark(itemId.value)
    }

    isBookmarked.value = !isBookmarked.value
  } catch (error) {
    console.error('Failed to toggle bookmark:', error)
  } finally {
    isBookmarkLoading.value = false
  }
}

// Handles reserving or unreserving an item
const handleReserve = async () => {
  console.log('Toggling reservation for item:', itemId.value)
  if (!item.value) return

  try {
    if (item.value.status === 'RESERVED') {
      // Unreserve the item
      await itemStore.unreserveItem(item.value.id)
      const updatedItem = await itemService.getItemById(itemId.value)
      console.log('Updated item after unreserve:', updatedItem)

      // Clear reservation data
      localStorage.removeItem(`reservation_${itemId.value}`)

      if (updatedItem) {
        // Force update of the item in the store
        const index = itemStore.items.findIndex((i) => i.id === itemId.value)
        if (index !== -1) {
          itemStore.items[index] = updatedItem
        } else {
          itemStore.items.push(updatedItem)
        }
      }
    } else {
      // Reserve the item
      await itemStore.reserveItem(item.value.id)
      const updatedItem = await itemService.getItemById(itemId.value)
      console.log('Updated item after reserve:', updatedItem)

      // Create a new reservation entry in localStorage
      const endTime = Date.now() + (TEST_MODE.value ? 30 * 1000 : 48 * 60 * 60 * 1000)
      localStorage.setItem(`reservation_${itemId.value}`, endTime.toString())

      if (updatedItem) {
        const index = itemStore.items.findIndex((i) => i.id === itemId.value)
        if (index !== -1) {
          itemStore.items[index] = updatedItem
        } else {
          itemStore.items.push(updatedItem)
        }
      }
    }
  } catch (error) {
    console.error('Error toggling reservation:', error)
  }
}


// Opens the edit modal with item data
const openEditModal = (item: Item | null) => {
  currentItem.value = item
  showEditModal.value = true
}

const closeEditModal = () => {
  showEditModal.value = false
  errorMessage.value = ''
}

// Gets the current item from the store
const item = computed(() => itemStore.getItemById(itemId.value))

// Determines if current user is the item's seller
const isCurrentUserOwner = computed(() => {
  if (!item.value) return false

  const userId =
    userStore.user?.id ||
    (localStorage.getItem('userId') ? parseInt(localStorage.getItem('userId')!) : null)

  if (!userId) return false

  return userId === item.value.seller.id
})

// Navigation to another item's detail page
const goToItem = (id: number) => {
  router.push(`/item/${id}`)
}

// Navigate to payment page for this item
const buyItem = (id: number) => {
  router.push(`/payment/${id}`)
}

// Gets the item to display (either edited or original)
const displayItem = computed(() => {
  if (currentItem.value) {
    return currentItem.value;
  }
  return itemStore.getItemById(itemId.value);
});

// Converts from edit form format to API format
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

// Archives an item (seller action)
const archiveItem = async () => {
  try {
    console.log('Archiving item:', itemId.value)
    await archivedItemService.archiveItem(itemId.value)
    if (item.value) {
      isArchived.value = true
    }
  } catch (error) {
    console.error('Error archiving item:', error)
  }
}

// Unarchives an item (seller action)
const unarchiveItem = async () => {
  try {
    const response = await itemStore.unarchiveItem(itemId.value || 0)
    console.log(response)
    if (item.value) {
      isArchived.value = false
    }
  } catch (error) {
    console.error('Error unarchiving item:', error)
  }
}

// Prepares item data for editing
const editItem = () => {
  if (item.value) {
    currentItem.value = { ...item.value }
    currentItemProps.value = convertToItemProps(item.value)
    showEditModal.value = true
  }
}

// Converts from API format to edit form format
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

// Handles reservation expiration
const handleReservationExpired = async (itemId: number) => {
  console.log('Reservation expired for item:', itemId);

  // Fetch updated item status
  await itemStore.fetchItemById(itemId);

  // Update the UI (equivalent to what updateReservationTimer would do on expiry)
  if (item.value) {
    // Force update of the item in the store
    const updatedItem = await itemService.getItemById(itemId);
    if (updatedItem) {
      const index = itemStore.items.findIndex((i) => i.id === itemId);
      if (index !== -1) {
        itemStore.items[index] = updatedItem;
      } else {
        itemStore.items.push(updatedItem);
      }
    }
  }
};
// Permanently deletes an item (seller action)
const deleteItem = async () => {
  if (!confirm(t('messages.deleteItemConfirmation'))) return

  try {
    await itemStore.deleteItem(itemId.value)
    alert(t('messages.deleteItemSuccess'))
    await router.push('/user/posts')
  } catch (error) {
    console.error('Error deleting item:', error)
  }
}

// Handles item update from edit form
const handleItemUpdate = async (updatedItem: ItemProps) => {
  try {
    const partialItem = convertToPartialItem(updatedItem)
    await itemService.updateItem(itemId.value, partialItem)
    console.log('Item updated successfully with ID:' + itemId.value)

    // Update local state immediately for a responsive UI
    if (currentItem.value) {
      const updatedLocalItem = JSON.parse(JSON.stringify(currentItem.value))

      updatedLocalItem.name = updatedItem.name
      updatedLocalItem.briefDescription = updatedItem.briefDescription
      updatedLocalItem.fullDescription = updatedItem.fullDescription
      updatedLocalItem.price = updatedItem.price
      updatedLocalItem.category = {
        ...updatedLocalItem.category,
        id: updatedItem.categoryId
      };

      currentItem.value = updatedLocalItem;
    }

    // Refresh the global item data in the store
    await itemStore.fetchItemById(itemId.value);

    closeEditModal();
  } catch (error: unknown) {
    const errorMsg = error instanceof Error ? error.message : t('messages.failedUpdateItem');
    console.error('Error updating item:', error);
    errorMessage.value = errorMsg;
  }
};

// Gets the seller's profile picture with fallback handling
const getSellerProfilePicture = () => {
  if (!item.value || !item.value.seller) return '/default-profile.jpg';

  const seller = item.value.seller;

  // Check for the format used in UserProfileView
  if ((seller as any).profileData && (seller as any).profileDataType) {
    return `data:${(seller as any).profileDataType};base64,${(seller as any).profileData}`;
  }

  // Check for the profilePictureUrl defined in the User interface
  if (seller.profilePictureUrl) {
    return seller.profilePictureUrl.toString();
  }

  return '/default-profile.jpg';
}

// Processes changes to item images
const handleImagesUpdated = async (imageChanges: any) => {
  if (!item.value || !item.value.id) return;

  try {
    const itemId = item.value.id;

    // Process temporary images (uploads)
    for (const tempImg of imageChanges.tempImages) {
      if (tempImg.file) {
        const formData = new FormData();
        formData.append('image', tempImg.file);
        formData.append('item', String(itemId));
        formData.append('primary', String(tempImg.primary));

        await imageStore.addImage(formData);
      }
    }

    // Process deleted images
    for (const deletedId of imageChanges.deletedIds) {
      await imageStore.deleteImage(deletedId, itemId);
    }

    // Update primary image if needed
    if (imageChanges.newPrimaryId && !imageChanges.tempImages.some((img: any) => img.id === imageChanges.newPrimaryId)) {
      await imageStore.setImageAsPrimary(imageChanges.newPrimaryId, itemId);
    }

    // Refresh the images in the store and reload the gallery
    await imageStore.refreshItemImages(itemId);

    if (imageGalleryRef.value) {
      imageGalleryRef.value.reloadImages();
    }
  } catch (error) {
    console.error('Error processing image changes:', error);
  }
};

// Fetches recommended items based on the current item
const getRecommendations = async () => {
  if (userStore.user) {
    return await itemStore.getRecommendedItems(itemId.value)
  }
}

// Navigate to messaging with the seller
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

// Gets image details for display with fallback
const imageDetails = computed(() => {
  if (!item.value) return{
    itemId: undefined,
    imageUrl: '/images/placeholder/placeholder-image.svg' }

  const image = imageStore.getImageByItemId(itemId.value) as any
  const imageUrl = image
    ? `data:${image.fileType};base64,${image.data}`
    : '/images/placeholder/placeholder-image.svg';

  return {
    itemId: itemId.value,
    imageUrl: imageUrl,
  }
})

// Formats the item location for display
const formattedAddress = computed(() => {
  if (!displayItem.value?.location) return '';

  const loc = displayItem.value.location;
  const parts = [
    loc.address,
    loc.city,
    loc.areaCode,
    loc.country
  ].filter(part => part && part.trim() !== '');

  return parts.join(', ');
});

// Navigate to the map view with item location
const navigateToMap = () => {
  if (displayItem.value?.location) {
    router.push({
      path: '/map',
      query: {
        address: formattedAddress.value,
        itemId: itemId.value.toString(),
        lat: displayItem.value.location.latitude,
        lng: displayItem.value.location.longitude
      }
    });
  }
};

// Checks if the current user is the seller of a sold item
const isSoldItem = computed(() => {
  return item.value?.status === 'SOLD' && isCurrentUserOwner.value
})

// Checks if the current user is the buyer of this item
const isBoughtItem = computed(() => {
  if (!item.value || !userStore.user) return false
  return item.value.status === 'SOLD' && item.value.buyer?.id === userStore.user.id
})

// Checks if the current user is the buyer
const isUserBuyer = computed(() => {
  if (!item.value || !authStore.user) return false;
  return Boolean(item.value.buyer && item.value.buyer.id === authStore.user.id);
});

// Determines if action buttons should be shown
const showActionButtons = computed(() => {
  return !isSoldItem.value && !isBoughtItem.value
})

// Gets the buyer's name with fallback
const buyerName = computed(() => {
  if (!item.value?.buyer) return 'Someone'
  return item.value.buyer.username || 'A user'
})

// Watch for language changes to update translations
watch(
  () => locale.value,
  (newLocale) => {
    translateItemContent(newLocale)
  },
)

// Component initialization
onMounted(async () => {
  isLoading.value = true;

  try {
    // Load recommendations
    const recommendations = await getRecommendations()
    items.value = recommendations || []

    // Fetch seller ratings and summary
    if (item.value && item.value.seller) {
      await fetchSellerRating();
    }

    // Check bookmark status if authenticated
    if (authStore.isAuthenticated && itemId.value) {
      try {
        isBookmarked.value = await itemStore.isItemBookmarked(itemId.value)
        isArchived.value = item.value?.archived || false
      } catch (error) {
        console.error('Error checking bookmark status:', error)
      }
    }

    // Check rating status - order matters for these checks
    await checkIfAlreadyRated();
    await checkCanRateSeller();
      startReservationTimer();

  } catch (error) {
    console.error('Error during component mount:', error);
  } finally {
    isLoading.value = false;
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

        <div v-if="item.status === 'SOLD' && isUserBuyer" class="status-banner reserved-by-you">
          <CircleCheck/>
          <span>{{ t('messages.boughtItem') }}</span>
        </div>

        <div v-else-if="item.status === 'SOLD'" class="status-banner reserved">
          <ShoppingBag/>
          <span>{{ t('messages.soldToAnother') }}</span>
        </div>

        <div v-else-if="item.status === 'RESERVED' && isCurrentUserOwner  "
             class="status-banner reserved">
          <Clock/>
          <span>{{ t('messages.reservedByOther') }}</span>
        </div>

        <div v-else-if="item.status === 'RESERVED' && !isCurrentUserOwner" class="status-banner reserved-by-you">
          <CalendarCheck />
          <div class="reservation-info">
            <span>{{ t('messages.youReserved') }}</span>
            <ItemReservationTimer
              :itemId="itemId"
              :testMode="TEST_MODE"
              :forceShow="true"
            @reservationExpired="handleReservationExpired"
            class="reservation-timer"
            />
          </div>
        </div>
        <!-- Item Details -->
        <h1 class="item-title">{{ displayItem?.name }}</h1>
        <p class="item-price">{{ displayItem?.price }}kr</p>


        <div class="item-metadata">
          <p class="item-location clickable" @click="navigateToMap">
            <MapPin class="location-icon"/> {{ formattedAddress }}
          </p>
          <p class="item-category">
            <span class="label">{{ t('listings.category') }}:</span>
            {{ translatedCategoryName || displayItem?.category.name }}
          </p>
        </div>

        <!-- Transaction Status Indicators -->
        <div v-if="isSoldItem && !isCurrentUserOwner" class="transaction-status sold">
            <CircleCheck/>
          <span>{{ buyerName }} {{ t('messages.someoneBought') }}</span>
        </div>

        <div v-if="isBoughtItem && isCurrentUserOwner" class="transaction-status bought">
          <ShoppingBag/>
          <span>{{ t('messages.boughtItem') }}</span>
        </div>

        <div class="description-container">
          <p class="brief-description">
            {{
              translatedBriefDescription ||
              displayItem?.briefDescription ||
              t('messages.noDescription')
            }}
          </p>
          <div class="description-divider"></div>
          <p class="full-description">
            {{
              translatedFullDescription ||
              displayItem?.fullDescription ||
              t('messages.noDescription')
            }}
          </p>
        </div>

        <!-- Action Buttons -->
        <div v-if="showActionButtons" class="button-container">
          <template v-if="isCurrentUserOwner">
            <!-- Owner actions - unchanged -->
            <div class="button-grid">
              <button class="btn btn-edit" @click="editItem">
                <Pencil/> {{ t('buttons.edit') }}
              </button>
              <button
                v-if="isCurrentUserOwner && !item.archived"
                class="btn btn-archive"
                @click="archiveItem"
              >
                <Archive/> {{ t('buttons.archive') }}
              </button>

              <button
                v-else-if="isCurrentUserOwner && item.archived"
                class="btn btn-archive"
                @click="unarchiveItem"
              >
                <ArchiveRestore/> {{ t('buttons.unarchive') }}
              </button>
              <button class="btn btn-delete" @click="deleteItem">
                <Trash/> {{ t('buttons.delete') }}
              </button>
            </div>
          </template>
          <template v-else>
            <!-- Non-owner actions -->
            <button
              class="btn"
              :class="[
                'btn-primary',
                item.status === 'SOLD' || (item.status === 'RESERVED' && isCurrentUserOwner)
                  ? 'btn-disabled'
                  : '',
              ]"
              @click="buyItem(itemId)"
              :disabled="
                item.status === 'SOLD' || (item.status === 'RESERVED' && isCurrentUserOwner)
              "
            >
              <ShoppingCart />
              {{
                item.status === 'SOLD'
                  ? 'Item Sold'
                  : item.status === 'RESERVED' && isCurrentUserOwner
                    ? 'Item Reserved'
                    : item.status === 'RESERVED' && !isCurrentUserOwner
                      ? t('buttons.completePurchase')
                      : t('buttons.buyNow')
              }}
            </button>

            <div class="button-grid">
              <button
                class="btn"
                :class="isBookmarked ? 'btn-bookmarked' : 'btn-secondary'"
                @click.prevent="toggleBookmark"
                :disabled="isBookmarkLoading"
              >
                <component :is="isBookmarked ? BookmarkCheck : Bookmark" class="icon" />
                {{ isBookmarked ? t('buttons.bookmarked') : t('buttons.bookmark') }}
              </button>

              <button
                class="btn"
                :class="item.status === 'RE' +
                 'SERVED' ? 'btn-reserved' : 'btn-secondary'"
                @click="handleReserve"
              >
                <component
                  :is="item.status === 'RESERVED' ? CalendarX : CalendarCheck"
                  class="icon"
                />
                {{ item.status === 'RESERVED' ? t('buttons.unreserve') : t('buttons.reserve') }}
              </button>
            </div>
          </template>
        </div>
      </div>
    </div>
    <div class="seller-section">
      <div class="section-header">
        <h2 class="section-title">{{ t('general.sellerInfo') }}</h2>
        <div class="section-divider"></div>
      </div>

      <div class="seller-card" v-if="item && item.seller">
        <div class="seller-avatar">
          <img :src="getSellerProfilePicture()" alt="Seller Profile" class="profile-image" />
        </div>
        <div class="seller-info">
          <h3 class="seller-fullname" v-if="item.seller.firstname && item.seller.lastname">
            {{ item.seller.firstname }} {{ item.seller.lastname }}
          </h3>
          <p class="seller-name">{{ item.seller.username }}</p>

          <!-- Seller Rating Summary -->
          <div class="seller-rating" v-if="sellerRating">
            <RatingStars
              :rating="sellerRating.averageRating || 0"
              :count="sellerRating.totalRatings || 0"
              :selectable="false"
            />
          </div>

          <p class="seller-email" v-if="!isCurrentUserOwner">{{ item.seller.email }}</p>

          <!-- User's Rating Display (if they've rated) -->
          <div v-if="hasAlreadyRated && userRating" class="user-rating">
            <h4 class="user-rating-title">{{ t('messages.yourRating') }}</h4>
            <div class="user-rating-content">
              <RatingStars :rating="userRating.score || 0" :showCount="false" :selectable="false" />
              <p v-if="userRating.comment" class="user-rating-comment">
                "{{ userRating.comment }}"
              </p>
              <p class="user-rating-date">
                Rated on {{ formatDate(userRating.ratingDate) }}
              </p>
            </div>
          </div>

          <!-- Rate seller button (only for buyers who completed a transaction and haven't rated yet) -->
          <div v-if="canRateSeller && !hasAlreadyRated" class="rating-action">
            <button
              class="btn btn-secondary rate-btn"
              @click="showRatingModal = true"
            >
              <i class="fas fa-star"></i> {{ t('messages.rateSeller') }}
            </button>
          </div>

          <button
            v-if="!isCurrentUserOwner && authStore.isAuthenticated"
            class="btn btn-secondary contact-btn"
            @click="contactSeller"
          >
            <MessageSquareMore/> {{ t('messages.contactSeller') }}
          </button>
        </div>
      </div>

      <!-- Rating Modal -->
      <div v-if="showRatingModal" class="modal-backdrop">
        <div class="rating-modal">
          <h3>Rate {{ item.seller.username }}</h3>

          <div class="rating-form">
            <div class="rating-select">
              <p>Your rating:</p>
              <RatingStars
                :rating="newRating.score"
                :selectable="true"
                :showCount="false"
                @update:rating="newRating.score = $event"
              />
            </div>

            <div class="rating-comment">
              <p>Your review (optional):</p>
              <textarea
                v-model="newRating.comment"
                rows="4"
                :placeholder="t('messages.shareExperience')"
              ></textarea>
            </div>

            <div class="rating-actions">
              <button class="btn btn-secondary" @click="showRatingModal = false">
                Cancel
              </button>
              <button
                class="btn btn-primary"
                @click="submitRating"
                :disabled="!newRating.score"
              >
                {{ t('messages.submitRating') }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Recommended Items Section -->
    <div class="recommendations-section">
      <div class="section-header">
        <h2 class="section-title">{{ t('messages.moreLikeThis') }}</h2>
        <div class="section-divider"></div>
      </div>
      <ItemCollection :items="items" :showPagination="false" />
    </div>
  </div>
  <div v-else class="loading-container">
    <div class="loading-spinner"></div>
    <p>{{ t('messages.loadingItem') }}</p>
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
.user-rating {
  margin: 1rem 0;
  padding: 0.75rem;
  background-color: #f8f9fa;
  border-radius: 0.5rem;
  border-left: 3px solid #4caf50;
}

.user-rating-title {
  font-size: 0.9rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  color: #333;
}

.user-rating-content {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.user-rating-comment {
  font-style: italic;
  color: #555;
  font-size: 0.9rem;
  margin: 0.25rem 0;
}

.user-rating-date {
  font-size: 0.8rem;
  color: #777;
}
.seller-rating {
  display: flex;
  flex-direction: column;
  margin: 8px 0;
}

.member-since {
  font-size: 14px;
  color: #666;
  margin-top: 4px;
}

.rating-action {
  margin-top: 12px;
}

.rate-btn {
  font-size: 14px;
  padding: 8px 12px;
  background-color: #f0f7ff;
}

.rate-btn:hover {
  background-color: #dceeff;
}

.rating-modal {
  background: white;
  border-radius: 12px;
  padding: 24px;
  max-width: 500px;
  width: 90%;
  box-shadow: 0 6px 30px rgba(0, 0, 0, 0.2);
}

.rating-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
  margin-top: 16px;
}

.rating-select {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.rating-comment textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #ddd;
  border-radius: 8px;
  resize: vertical;
  font-family: inherit;
}

.rating-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 8px;
}

.seller-section {
  margin-top: 40px;
  margin-bottom: 40px;
  background-color: #ffffff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: box-shadow 0.3s ease;
}

.seller-section:hover {
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}

.seller-card {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 16px 0;
}

@media (max-width: 576px) {
  .seller-card {
    flex-direction: column;
    text-align: center;
  }
}

.seller-avatar {
  flex-shrink: 0;
}

.profile-image {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #f0f7ff;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}

.seller-info {
  flex-grow: 1;
}

.seller-name {
  font-size: 16px;
  color: #2b6cb0;
  margin: 0 0 4px 0;
}

.seller-fullname {
  font-size: 22px;
  font-weight: 700;

  color: #4a5568;
  margin: 0 0 8px 0;
}

.seller-id, .seller-email {
  font-size: 14px;
  color: #718096;
  margin: 4px 0;
}

.seller-role {
  margin: 8px 0;
}

.reservation-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.reservation-timer {
  display: flex;
  align-items: center;
  font-size: 14px;
  font-weight: 700;
  color: #0366d6;
  background-color: rgba(255, 255, 255, 0.6);
  padding: 4px 8px;
  border-radius: 4px;
  gap: 6px;
}

.timer-icon {
  width: 16px;
  height: 16px;
}

.timer-text {
  font-family: monospace;
}

.role-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.role-badge.user {
  background-color: #e6fffa;
  color: #319795;
  border: 1px solid #b2f5ea;
}
.reservation-timer {
  display: flex !important;
  align-items: center;
  font-size: 14px;
  font-weight: 700;
  color: #0366d6;
  background-color: rgba(255, 255, 255, 0.6);
  padding: 4px 8px;
  border-radius: 4px;
  gap: 6px;
  margin-top: 8px;
}

.reservation-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.timer-icon {
  width: 16px;
  height: 16px;
}

.timer-text {
  font-family: monospace;
}
.contact-btn {
  margin-top: 12px;
}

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

.btn-edit {
  background-color: #ebf8ff;
  color: #3498db;
  border: 1px solid #bee3f8;
}

.btn-edit:hover {
  background-color: #7fc3f1;
  color: black;
}

.btn-archive {
  background-color: #f0fff4;
  color: #38a169;
  border: 1px solid #c6f6d5;
}

.btn-archive:hover {
  background-color: #22c55e;
  color: black;
}

.btn-delete {
  background-color: #fff5f5;
  color: #ef4444;
  border: 1px solid #fed7d7;
}

.btn-delete:hover {
  background-color: #f87171;
  color: black;
}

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
