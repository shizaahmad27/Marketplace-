<script setup lang="ts">
/**
 * UserProfileView.vue
 * This component manages a user's profile page, displaying personal information,
 * handling profile updates (including image upload), and showing item collections
 * organized by status (active, bookmarked, reserved, bought, etc.)
 */
import { ApiResponse, Item } from '@/types/types'
import RatingStars from '@/components/rating/RatingStars.vue'
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import userService from '@/services/user/userService'
import EditUserProfileComponent from '@/components/userProfile/EditUserProfileComponent.vue'
import { useAuthStore } from '@/stores/auth'
import { useImageStore } from '@/stores/imageStore'
import { useUserStore } from '@/stores/userStore'
import { useFilterStore } from '@/stores/filterStore'
import { useItemStore } from '@/stores/itemStore'
import { useI18n } from 'vue-i18n'
import { useProfileItemStore } from '@/stores/profileItemStore'
import { useRatingStore } from '@/stores/ratingStore.ts'
import ItemList from '@/components/item/ItemList.vue'

// Initialize stores for data management
const profileItemStore = useProfileItemStore()
const itemStore = useItemStore()
const authStore = useAuthStore()
const router = useRouter()
const imageStore = useImageStore()
const userStore = useUserStore()
const filterStore = useFilterStore()
const ratingStore = useRatingStore()
const { t } = useI18n()

// Item collections from stores
const bookmarkedItems = computed(() => profileItemStore.bookmarkedItems)
const boughtItems = computed(() => profileItemStore.boughtItems)
const reservedItems = computed(() => profileItemStore.reservedItems)
const TEST_MODE = ref<boolean>(false);


// UI state management
const user = ref<any>({})
const showModal = ref(false)
const isUploading = ref(false)
const errorMessage = ref('')
const imageUpdateKey = ref(0)
const userRatings = ref<any[]>([])
const ratingSummary = ref<{ averageRating: number; totalRatings: number }>({
  averageRating: 0,
  totalRatings: 0,
})
const loadingRatings = ref(false)
const hover = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)
const defaultProfileImage = '/images/profilePage/profile-pic.jpg'
const isMenuOpen = ref(false)

// Formats date to a more readable presentation
const formatDate = (dateString: string) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  })
}

// Retrieves user ratings and summary
const fetchUserRatings = async () => {
  if (!user.value?.id) return

  loadingRatings.value = true
  try {
    userRatings.value = await ratingStore.fetchSellerRatings(user.value.id)
    ratingSummary.value = await ratingStore.fetchRatingSummary(user.value.id)
  } catch (error) {
    console.error('Error fetching user ratings:', error)
  } finally {
    loadingRatings.value = false
  }
}

// handle reservation expiration
const handleReservationExpired = async (itemId: number) => {
  console.log('Reservation expired for item:', itemId);

  try {
    // First, ensure the item is updated in the itemStore
    await itemStore.fetchItemById(itemId);

    // Then refresh all the profile item collections that might be affected
    if (authStore.user?.id) {
      const userId = authStore.user.id;

      // Refresh the reserved items (this item should no longer be in this list)
      await profileItemStore.getUserReservedItems(userId);

      // Refresh active items (the item should now appear here)
      await profileItemStore.getUserActiveItems(userId);

      // Optionally refresh other collections if needed
      await profileItemStore.fetchProfileItemsByUserId(userId);
    }
  } catch (error) {
    console.error('Error refreshing data after reservation expired:', error);
  }
};


// Navigation to admin panel for admin users
const goToAdminPage = () => {
  router.push({ name: 'admin' })
  console.log('Admin button clicked, redirecting to admin page...')
  isMenuOpen.value = false
}

// Checks if current user has admin privileges
const isUserAdmin = computed(() => {
  return userStore.isAdmin() || authStore.user?.role === 'ADMIN' || user.value?.role === 'ADMIN'
})
// Gets profile image source with fallback to default
const getProfileImageSrc = computed(() => {
  if (!user.value || !user.value.profileData || !user.value.profileDataType) {
    return defaultProfileImage
  }
  return `data:${user.value.profileDataType};base64,${user.value.profileData}`
})

// Limited item collections for dashboard display
const limitedBoughtItems = computed(() => {
  return profileItemStore.boughtItems.slice(0, 4)
})

const limitedPostedItems = computed(() => {
  return profileItemStore.activeItems.slice(0, 4)
})

const limitedReservedItems = computed(() => {
  console.log(profileItemStore.reservedItems)
  const items = profileItemStore.reservedItems.slice(0, 4)
  console.log('Reserved items:', items)
  return items
})

const limitedBookmarkedItems = computed(() => {
  return profileItemStore.bookmarkedItems.slice(0, 4)
})

// Navigation to full user posts view
const goToAllUserPosts = () => {
  router.push('/user/posts')
}

// User logout and redirection
const logout = async () => {
  try {
    await authStore.logout()
    console.log('Redirecting to login page...')
    await router.replace('/login')
  } catch (error) {
    console.error('Error during logout:', error)
    await router.replace('/login')
  }
}

// Modal controls for editing profile
const showModalFunc = () => {
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  errorMessage.value = ''
}

// Gets user profile data from API
const fetchUserData = async () => {
  try {
    console.log('Fetching user data from backend...')
    const response = await userService.getUserProfile()
    console.log('Fetched user data:', response.data)
    user.value = response.data
  } catch (error: any) {
    console.error('Error fetching user data', error)
    errorMessage.value = error.message
  }
}

// Triggers file selection dialog for profile image
const triggerFileInput = () => {
  if (fileInput.value) {
    fileInput.value.click()
  }
}

// Converts file to base64 for processing
const fileToBase64 = (file: File): Promise<string> => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        const base64Data = reader.result.split(',')[1]
        resolve(base64Data)
      } else {
        reject(new Error('Failed to convert file to base64'))
      }
    }
    reader.onerror = (error) => reject(error)
  })
}

// Processes and uploads profile picture with optimistic UI update
const updateProfilePicture = async (event: Event) => {
  const target = event.target as HTMLInputElement
  if (!target.files?.length) return

  const file = target.files[0]

  // File size validation
  const maxSizeInMB = 10
  const fileSizeInMB = file.size / (1024 * 1024)

  if (fileSizeInMB > maxSizeInMB) {
    alert(`File size exceeds ${maxSizeInMB}MB. Please select a smaller image.`)
    if (fileInput.value) fileInput.value.value = ''
    return
  }

  isUploading.value = true

  try {
    // Convert file to base64 directly in the browser
    const base64Data = await fileToBase64(file)
    const mimeType = file.type

    // Update UI immediately with local base64 data for instant feedback
    user.value = {
      ...user.value,
      profileData: base64Data,
      profileDataType: mimeType,
    }

    // Force component to re-render
    imageUpdateKey.value++

    // Send the update to the server
    const formData = new FormData()
    formData.append('image', file)
    formData.append('user', user.value.id.toString())

    // Send to server without waiting for response to update UI
    imageStore
      .updateProfilePicture(formData)
      .then((response: unknown) => {
        console.log('Server confirmed profile picture update:', response)

        // Handle response if it has the expected structure
        if (response && typeof response === 'object') {
          const apiResponse = response as ApiResponse

          if (apiResponse.data?.profileData && apiResponse.data.profileData !== base64Data) {
            user.value = {
              ...user.value,
              profileData: apiResponse.data.profileData,
              profileDataType: apiResponse.data.profileDataType || mimeType,
            }
            imageUpdateKey.value++
          }
        }

        // Update auth store with new profile image
        if (authStore.user) {
          authStore.updateUser({
            ...authStore.user,
            profileData: user.value.profileData,
            profileDataType: user.value.profileDataType,
          })
        }
      })
      .catch((error) => {
        console.error('Server error when updating profile picture:', error)
      })
  } catch (error) {
    console.error('Error processing profile picture:', error)
  } finally {
    isUploading.value = false
    if (fileInput.value) fileInput.value.value = ''
  }
}

// Ensures image updates trigger re-renders
watch(
  () => imageUpdateKey.value,
  (newVal) => {
    console.log('imageUpdateKey changed to:', newVal)
  },
)

// Items the user has bookmarked but are no longer available
const unavailableItems = computed(() => {
  return itemStore.items
    .filter((item) => {
      // Check if user is not the owner
      const userId = userStore.user?.id || parseInt(localStorage.getItem('userId') || '0')
      const isNotOwner = item.seller?.id !== userId

      // Check if item is in user's bookmarks
      const isBookmarked = bookmarkedItems.value.some(
        (bookmarkedItem) => bookmarkedItem.id === item.id,
      )

      // Check if item is sold or reserved
      const isUnavailable = item.status === 'SOLD' || item.status === 'RESERVED'

      return isBookmarked && isNotOwner && isUnavailable
    })
    .map((item) => ({
      ...item,
      statusLabel: item.status === 'SOLD' ? 'Sold' : 'Reserved',
    }))
})

// Handles the refresh of profile data
const refreshProfileData = async () => {
  if (!authStore.user?.id) return;

  const userId = authStore.user.id;

  try {
    // Refresh all item collections
    await profileItemStore.fetchProfileItemsByUserId(userId);
    await profileItemStore.getUserBookmarks(userId);
    await profileItemStore.getUserActiveItems(userId);
    await profileItemStore.getUserArchivedItems(userId);
    await profileItemStore.getUserReservedItems(userId);
    await profileItemStore.getUserSoldItems(userId);
    await profileItemStore.getUserBoughtItems(userId);
  } catch (error) {
    console.error('Error refreshing profile data:', error);
  }
};


// Handles profile information updates
const handleSubmitfunc = async (formData: any) => {
  console.log('handleSubmitfunc triggered with:', formData)
  try {
    // Update profile with user service
    const response = await userService.updateUserProfile(formData)
    console.log('Profile updated successfully:', response)

    // Update local user data
    user.value = {
      ...user.value,
      firstname: formData.firstname,
      lastname: formData.lastname,
      username: formData.username,
    }

    // Update auth store user data
    if (authStore.user) {
      await authStore.updateUser({
        ...authStore.user,
        firstname: formData.firstname,
        lastname: formData.lastname,
        username: formData.username,
      })
    }

    closeModal()
  } catch (error: any) {
    console.error('Error updating profile:', error)
    errorMessage.value = error.message || 'Failed to update profile'
  }
}

// Component initialization and data loading
onMounted(async () => {
  window.scrollTo(0, 0)
  await authStore.checkAuth()

  console.log('Auth store token:', authStore.token)
  if (!authStore.token) {
    console.log('No token available, redirecting to login')
    await router.push('/login')
    return
  }

  console.log('Auth store user:', authStore.user)
  if (authStore.user) {
    user.value = authStore.user
    console.log('User data from auth store:', user.value)
    if (user.value.id) {
      console.log('User ID for filtering:', user.value.id)
      filterStore.filterItemsBySellerId(user.value.id)
    }
  } else {
    if (!user.value?.profileData && user.value.id) {
      await fetchUserData()
      imageUpdateKey.value = 1
    }
    console.log('User data fetched:', user.value)

    if (user.value?.id) {
      console.log('Filtering items by seller ID:', user.value.id)
    }
  }

  // Load all user item collections
  await profileItemStore.fetchProfileItemsByUserId(authStore.user?.id || 0)
  await profileItemStore.getUserBookmarks(authStore.user?.id || 0)
  profileItemStore.getUserArchivedItems(authStore.user?.id || 0)
  profileItemStore.getUserReservedItems(authStore.user?.id || 0)
  profileItemStore.getUserBoughtItems(authStore.user?.id || 0)
  profileItemStore.getUserActiveItems(authStore.user?.id || 0)
  profileItemStore.getUserSoldItems(authStore.user?.id || 0)

  await imageStore.getImagesForItems(profileItemStore.items)
  await fetchUserRatings()
})

// Items posted by the current user
const userPostedItems = computed(() => filterStore.itemsBySeller)
</script>
<template>
  <div class="profile-page">
    <!-- Include Material Icons -->
    <link href="https://fonts.googleapis.com/icon?family=Material+Icons" rel="stylesheet" />

    <!-- Navigation Header -->
    <header class="app-header">
      <div class="app-name">{{ t('profile.title') }}</div>
      <nav class="nav-actions">
        <div class="menu-icons">
          <!-- Only show this button if user is an admin -->
          <button class="admin-button" v-if="isUserAdmin" @click="goToAdminPage">
            <span class="material-icons">admin_panel_settings</span> {{ t('profile.admin') }}
          </button>

          <button class="edit-button" @click="showModalFunc">
            <span class="material-icons">edit</span> {{ t('profile.editProfile') }}
          </button>

          <button class="logout-button" @click="logout">
            <span class="material-icons">exit_to_app</span> {{ t('profile.logout') }}
          </button>
        </div>
      </nav>
    </header>

    <!-- Main Content Section -->
    <main class="main-container">
      <section class="user-content">
        <!-- Profile Sidebar Section -->
        <aside class="profile-section">
          <div class="profile-container">
            <div class="image-wrapper" @mouseover="hover = true" @mouseleave="hover = false">
              <img
                class="img"
                :src="getProfileImageSrc"
                alt="Profile"
                @click="triggerFileInput"
                :key="imageUpdateKey"
              />
              <div class="edit-overlay" v-show="hover && !isUploading" @click="triggerFileInput">
                <span class="material-icons">edit</span>
              </div>
            </div>
            <input
              type="file"
              ref="fileInput"
              @change="updateProfilePicture"
              :disabled="isUploading"
              style="display: none"
              accept="image/png, image/jpeg, image/gif, image/jpg"
            />
            <div v-if="isUploading" class="loading-indicator">
              <span class="material-icons loading-icon">sync</span> {{ t('profile.uploaded') }}
            </div>
            <div class="profile-info">
              <h2>{{ user.username }}</h2>
              <p class="user-email">{{ user.email }}</p>
              <p class="user-name">{{ user.firstname }} {{ user.lastname }}</p>
            </div>
            <div class="stats-container">
              <div class="stat-item">
                <span class="stat-count">{{ profileItemStore.activeItems.length }}</span>
                <span class="stat-label">{{ t('profile.stats.active') }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-count">{{ bookmarkedItems.length }}</span>
                <span class="stat-label">{{ t('profile.stats.bookmarked') }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-count">{{ boughtItems.length }}</span>
                <span class="stat-label">{{ t('profile.stats.bought') }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-count">{{ reservedItems.length }}</span>
                <span class="stat-label">{{ t('profile.stats.reserved') }}</span>
              </div>
            </div>
            <div class="items-section ratings-section">
              <div class="section-header">
                <h2>{{ t('messages.ratingsAndReviews') }}</h2>
              </div>

              <div v-if="loadingRatings" class="loading-ratings">
                <span class="material-icons loading-icon">sync</span> {{t('messages.loadingRatings')}}
              </div>

              <div v-else-if="userRatings.length === 0" class="no-items-message">
                <span class="material-icons">star_border</span>
                <p>{{ t('messages.noRatings') }}</p>
              </div>

              <div v-else class="ratings-container">
                <div class="rating-summary">
                  <div class="average-rating">
                    <div class="rating-value">{{ ratingSummary.averageRating.toFixed(1) }}</div>
                    <RatingStars
                      :rating="ratingSummary.averageRating"
                      :showCount="false"
                      :selectable="false"
                    />
                    <div class="rating-count">{{ ratingSummary.totalRatings }} {{t('messages.ratings')}}</div>
                  </div>
                </div>

                <div class="rating-list">
                  <div v-for="rating in userRatings" :key="rating.id" class="rating-item">
                    <div class="rating-header">
                      <RatingStars :rating="rating.score" :showCount="false" :selectable="false" />
                      <div class="rating-date">{{ formatDate(rating.ratingDate) }}</div>
                    </div>
                    <div class="rating-comment" v-if="rating.comment">
                      {{ rating.comment }}
                    </div>
                    <div class="rating-buyer">
                      by {{ rating.buyer?.username || `User #${rating.buyer?.id}` || 'Unknown User' }}
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </aside>

        <!-- Main Content Area -->
        <div class="content-section">
          <!-- Listed Items Section -->
          <div class="items-section">
            <div class="section-header">
              <h2>{{ t('profile.sections.listedItems') }}</h2>
              <button class="show-all-button" @click="goToAllUserPosts">
                <span class="material-icons">visibility</span> {{ t('profile.sections.showAll') }}
              </button>
            </div>
            <div class="items-container">
              <ItemList
                :items="limitedPostedItems"
                :showStatusIndicators="true"
                :showPagination="false"
                class="profile-item-list"
              />
            </div>

            <div class="items-container">
              <div v-if="limitedPostedItems.length === 0" class="no-items-message">
                <span class="material-icons">inventory_2</span>
                <p>{{ t('profile.emptyStates.noListedItems') }}</p>
              </div>
            </div>
          </div>

          <!-- Bookmarked Items Section -->
          <div class="items-section">
            <div class="section-header">
              <h2>{{ t('profile.sections.bookmarkedItems') }}</h2>
            </div>
            <div class="items-container">
              <div v-if="bookmarkedItems.length === 0" class="no-items-message">
                <span class="material-icons">bookmark_border</span>
                <p>{{ t('profile.emptyStates.noBookmarkedItems') }}</p>
              </div>
              <div v-else class="items-container">
                <ItemList
                  :items="limitedBookmarkedItems"
                  :showStatusIndicators="true"
                  :showPagination="false"
                />
              </div>
            </div>
          </div>

          <!-- Bought Items Section -->
          <div class="items-section">
            <div class="section-header">
              <h2>{{ t('profile.sections.boughtItems') }}</h2>
            </div>
            <div class="items-container">
              <div v-if="boughtItems.length === 0" class="no-items-message">
                <span class="material-icons">shopping_bag</span>
                <p>{{ t('profile.emptyStates.noPurchasedItems') }}</p>
              </div>
              <div v-else class="items-container">
                <ItemList
                  :items="limitedBoughtItems"
                  :showStatusIndicators="true"
                  :showPagination="false"
                />
              </div>
            </div>
          </div>

          <!-- Reserved Items Section -->
          <div class="items-section">
            <div class="section-header">
              <h2>{{ t('profile.sections.reservedItems') }}</h2>
              <button
                v-if="reservedItems.length > 0"
                class="refresh-button"
                @click="refreshProfileData"
                title="Refresh reservation status"
              >
                <span class="material-icons">refresh</span>
              </button>
            </div>
            <div class="items-container">
              <div v-if="reservedItems.length === 0" class="no-items-message">
                <span class="material-icons">shopping_bag</span>
                <p>{{ t('profile.emptyStates.noReservedItems') }}</p>
              </div>
              <div v-else class="items-container">
                <ItemList
                  :items="limitedReservedItems"
                  :showStatusIndicators="true"
                  :showPagination="false"
                  :showReservationTimers="true"
                  :testMode="TEST_MODE"
                  @itemUpdated="handleReservationExpired"
                />
              </div>
            </div>
          </div>


        </div>
      </section>
    </main>

    <!-- Modal for editing profile -->
    <div v-if="showModal" class="modal-backdrop">
      <edit-user-profile-component
        v-if="user"
        :initialProfile="{
          firstname: user.firstname || '',
          lastname: user.lastname || '',
          username: user.username || '',
        }"
        @cancel="closeModal"
        @handleSubmit="handleSubmitfunc"
        :errorMessage="errorMessage"
      />
    </div>
  </div>
</template>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.profile-page {
  font-family: 'Roboto', Arial, sans-serif;
  background: #f5f7fa;
  color: #333;
  min-height: 100vh;
}

.app-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  background: linear-gradient(to right, #2c3e50, #4a6572);
  color: white;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  border-radius: 15px;
  margin: 20px;
  width: calc(100% - 40px);
  z-index: 1000;
}

.app-name {
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.main-container {
  width: 100%;
  padding: 20px;
  display: flex;
  flex-direction: column;
  position: relative;
}

.user-content {
  display: flex;
  gap: 30px;
}

.profile-section {
  width: 26%;
  flex-shrink: 0;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 120px;
  height: max-content;
  max-height: calc(100vh - 140px);
  overflow-y: auto;
}

.profile-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 20px;
}

.image-wrapper {
  position: relative;
  width: 150px;
  height: 150px;
  border-radius: 50%;
  overflow: hidden;
  margin-bottom: 25px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  border: 4px solid #fff;
  transition: all 0.3s ease;
}

.image-wrapper:hover {
  transform: scale(1.03);
  box-shadow: 0 12px 25px rgba(0, 0, 0, 0.15);
}

.image-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: all 0.3s ease;
}

.edit-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  color: white;
  background-color: rgba(0, 0, 0, 0.6);
  opacity: 0;
  transition: opacity 0.3s;
  cursor: pointer;
}

.edit-overlay .material-icons {
  font-size: 32px;
  margin: 0;
}

.image-wrapper:hover .edit-overlay {
  opacity: 1;
}

.profile-info {
  text-align: center;
  margin-bottom: 25px;
  width: 100%;
}

.profile-info h2 {
  font-size: 22px;
  margin-bottom: 8px;
  color: #2c3e50;
}

.user-email,
.user-name {
  color: #666;
  margin-bottom: 5px;
  font-size: 14px;
}

.stats-container {
  display: flex;
  justify-content: space-around;
  width: 100%;
  padding: 20px 0;
  border-top: 1px solid #eaeaea;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  transition: transform 0.2s ease;
  padding: 5px 10px;
}

.stat-item:hover {
  transform: translateY(-3px);
}

.stat-count {
  font-size: 20px;
  font-weight: bold;
  color: #2c3e50;
}

.stat-label {
  font-size: 13px;
  color: #666;
  margin-top: 3px;
}
.refresh-button {
  background: none;
  border: none;
  cursor: pointer;
  color: #3498db;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  transition: all 0.2s ease;
}

.refresh-button:hover {
  background-color: rgba(52, 152, 219, 0.1);
  transform: rotate(180deg);
}

.refresh-button .material-icons {
  font-size: 20px;
}

/* Adjust the section header to accommodate the refresh button */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  /* Other existing styles */
}
.content-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 30px;
  position: sticky;
  top: 120px;
  max-height: calc(100vh - 140px);
  overflow-y: auto;
  padding-right: 15px;
}

.items-section {
  background: white;
  border-radius: 12px;
  padding: 25px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  position: relative;
}

.items-section:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #eaeaea;
}

.section-header h2 {
  font-size: 20px;
  color: #2c3e50;
  font-weight: 600;
}

.items-container {
  position: relative;
  width: 100%;
}

.ratings-section {
  margin-top: 30px;
}

.rating-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-height: 300px;
  overflow-y: auto;
  padding-right: 8px;
}

.rating-list::-webkit-scrollbar {
  width: 6px;
}

.rating-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 10px;
}

.rating-list::-webkit-scrollbar-thumb {
  background: #c0c0c0;
  border-radius: 10px;
}

.rating-list::-webkit-scrollbar-thumb:hover {
  background: #a0a0a0;
}

.rating-list::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 30px;
  background: linear-gradient(transparent, rgba(255, 255, 255, 0.9));
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.2s;
}

.rating-list.scrollable::after {
  opacity: 1;
}

.rating-summary {
  display: flex;
  justify-content: center;
  margin-bottom: 24px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 10px;
}

.average-rating {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.rating-value {
  font-size: 48px;
  font-weight: 700;
  color: #2b6cb0;
  line-height: 1;
}

.rating-count {
  color: #666;
  margin-top: 4px;
  font-size: 14px;
}

.rating-item {
  background-color: white;
  border: 1px solid #eaeaea;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.03);
  transition: all 0.2s ease;
}

.rating-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.rating-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.rating-date {
  color: #666;
  font-size: 14px;
}

.rating-comment {
  font-size: 15px;
  line-height: 1.6;
  margin-bottom: 12px;
  white-space: pre-line;
}

.rating-buyer {
  font-size: 13px;
  color: #666;
  text-align: right;
  font-style: italic;
}

.refresh-button {
  background: none;
  border: none;
  cursor: pointer;
  color: #3498db;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  transition: all 0.2s ease;
}

.refresh-button:hover {
  background-color: rgba(52, 152, 219, 0.1);
  transform: rotate(180deg);
}

.refresh-button .material-icons {
  font-size: 20px;
}

/* Adjust the section header to accommodate the refresh button */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  /* Other existing styles */
}
/* Buttons */
.edit-button,
.logout-button,
.admin-button,
.show-all-button {
  display: flex;
  align-items: center;
  padding: 10px 16px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.edit-button {
  background-color: #3498db;
  color: white;
}

.edit-button:hover {
  background-color: #7fc3f1;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  color: black;
}

.logout-button {
  background-color: rgba(255, 255, 255, 0.2);
  color: white;
}

.logout-button:hover {
  background-color: rgba(255, 255, 255, 0.74);
  transform: translateY(-2px);
  color: black;
}

.admin-button {
  background-color: #3498db;
  color: white;
}

.admin-button:hover {
  background-color: #7fc3f1;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  color: black;
}

.show-all-button {
  background-color: #3498db;
  color: white;
}

.show-all-button:hover {
  background-color: #74bff4;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  color: black;
}

.show-all-button .material-icons {
  margin-right: 5px;
  font-size: 16px;
}

.material-icons {
  font-size: 18px;
  margin-right: 6px;
}

.nav-actions {
  display: flex;
  align-items: center;
}

.menu-icons {
  display: flex;
  gap: 15px;
}

.loading-indicator {
  margin-top: 10px;
  color: #3498db;
  font-weight: 500;
  display: flex;
  align-items: center;
}

.loading-icon {
  animation: spin 1s infinite linear;
  margin-right: 8px;
}

.loading-ratings {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  color: #2b6cb0;
}

.loading-ratings .loading-icon {
  animation: spin 1s infinite linear;
  margin-right: 8px;
}

.no-items-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 40px 20px;
  color: #999;
  background: #f9f9f9;
  border-radius: 8px;
  text-align: center;
}

.no-items-message .material-icons {
  font-size: 48px;
  margin-bottom: 16px;
  color: #bbb;
}

.no-items-message p {
  font-size: 16px;
}

/* Empty state message */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 50px 20px;
  text-align: center;
}

.empty-state-icon {
  font-size: 64px;
  color: #ccc;
  margin-bottom: 20px;
}

.empty-state-text {
  font-size: 16px;
  color: #666;
}

.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.bottom-spacer {
  height: 80vh;
  width: 100%;
}

@media (max-width: 1100px) {
  .user-content {
    flex-direction: column;
  }

  .profile-section,
  .content-section {
    position: relative;
    width: 100%;
    max-height: none;
    overflow-y: visible;
    top: 0;
  }

  .profile-section {
    margin-bottom: 30px;
  }

  .content-section {
    padding-right: 0;
  }

  .bottom-spacer {
    height: 100px;
  }
}

@media (max-width: 768px) {
  .app-header {
    padding: 12px 15px;
    flex-direction: column;
    gap: 10px;
    text-align: center;
    width: 100%;
    margin: 0;
    border-radius: 0;
  }

  .main-container {
    padding: 15px;
  }

  .items-section {
    padding: 20px 15px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .show-all-button {
    align-self: flex-end;
  }

  .profile-container {
    padding: 20px 15px;
  }

  .stats-container {
    flex-wrap: wrap;
  }

  .stat-item {
    flex-basis: 50%;
    margin-bottom: 15px;
  }
}

@media (max-width: 480px) {
  .menu-icons {
    flex-direction: column;
    gap: 10px;
    width: 100%;
  }

  .edit-button,
  .logout-button {
    width: 100%;
    justify-content: center;
  }
}
</style>
