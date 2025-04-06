<template>
  <div>
    <!-- Profile Header Section -->
    <div class="profile">
      <h1>User Profile</h1>
      <div v-if="user && user.name">
        <p>Name: {{ user.name }}</p>
        <p>Email: {{ user.email }}</p>
        <!-- Add more user fields as needed -->
      </div>
    </div>

    <!-- Include Material Icons -->
    <link href="https://fonts.googleapis.com/icon?family=Material+Icons" rel="stylesheet" />

    <!-- Navigation Header -->
    <header>
      <div class="app-name">Your Profile</div>
      <nav>
        <div class="menu-icons">
          <button class="edit-button" @click="showModalFunc">
            <span class="material-icons">edit</span> Edit Profile
          </button>
          <button class="logout-button" @click="logout">
            <span class="material-icons">exit_to_app</span> Log out
          </button>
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
      </nav>
    </header>

    <!-- Main Content Section -->
    <main>
      <section class="user-content">
        <!-- Main Content Area -->
        <div class="content-section">
          <!-- Listed Items Section -->
          <div class="items-section">
            <div class="section-header">
              <h2>Your Listed Items</h2>
              <button class="show-all-button" @click="goToAllUserPosts">
                <span class="material-icons">visibility</span> Show All
              </button>
            </div>

            <div class="items-grid">
              <div class="scrollable-container">
                <ItemList :items="limitedPostedItems" />
              </div>
            </div>
          </div>

          <!-- Bookmarked Items Section -->
          <div class="items-section">
            <div class="section-header">
              <h2>Bookmarked Items</h2>
            </div>
            <div class="items-grid">
              <div v-if="bookmarkedItems.length === 0" class="no-items-message">
                <span class="material-icons">bookmark_border</span>
                <p>No bookmarked items available</p>
              </div>
              <div
                v-for="(bookmark, index) in bookmarkedItems"
                :key="`bookmark-${index}`"
                class="item-card"
                @click="bookmark.item && navigateToItem(bookmark.item.id)"
              >
                <div class="item-image">
                  <img v-if="bookmark.item?.imageUrl" :src="bookmark.item?.imageUrl" :alt="bookmark.item.name" />
                  <div v-else class="no-image">
                    <span class="material-icons">image_not_supported</span>
                  </div>
                </div>
                <div class="item-details">
                  <h3>{{ bookmark.item?.name }}</h3>
                  <p class="price">{{ bookmark.item?.price }}kr</p>
                </div>
              </div>
            </div>
          </div>

          <!-- Bought Items Section -->
          <div class="items-section">
            <div class="section-header">
              <h2>Bought Items</h2>
            </div>
            <div class="items-grid">
              <div v-if="boughtItems.length === 0" class="no-items-message">
                <span class="material-icons">shopping_bag</span>
                <p>No purchased items yet</p>
              </div>
              <div class="scrollable-container">
                <ItemList :items="limitedBoughtItems" />
              </div>
            </div>
          </div>

          <!-- Reserved Items Section -->

          <div class="items-section">
            <div class="section-header">
              <h2>Reserved Items</h2>
            </div>
            <div class="items-grid">
              <div v-if="reservedItems.length === 0" class="no-items-message">
                <span class="material-icons">shopping_bag</span>
                <p>No reserved items yet</p>
              </div>
              <div class="scrollable-container">
                <ItemList :items="limitedReservedItems" />
              </div>
            </div>
          </div>
        </div>


        <!-- Profile Sidebar Section -->
        <aside class="profile-section">
          <div class="profile-container">
            <div class="image-wrapper" @mouseover="hover = true" @mouseleave="hover = false">
              <img class="img" :src="getProfileImageSrc" alt="Profile" @click="triggerFileInput" />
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
              <span class="material-icons loading-icon">sync</span> Uploading...
            </div>
            <div class="profile-info">
              <h2>{{ user.username }}</h2>
              <p class="user-email">{{ user.email }}</p>
              <p class="user-name">{{ user.firstname }} {{ user.lastname }}</p>
            </div>
            <div class="stats-container">
              <div class="stat-item">
                <span class="stat-count">{{ formattedPostedItems.length }}</span>
                <span class="stat-label">Listed</span>
              </div>
              <div class="stat-item">
                <span class="stat-count">{{ bookmarkedItems.length }}</span>
                <span class="stat-label">Saved</span>
              </div>
              <div class="stat-item">
                <span class="stat-count">{{ boughtItems.length }}</span>
                <span class="stat-label">Bought</span>
              </div>
              <div class="stat-item">
                <span class="stat-count">{{ reservedItems.length }}</span>
                <span class="stat-label">Reserved</span>
              </div>
            </div>
          </div>
        </aside>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import userService from '@/services/user/userService'
import {bookmarkService} from '@/services/bookmark/bookmarkService'
import EditUserProfileComponent from '@/components/userProfile/EditUserProfileComponent.vue'
import { useAuthStore } from '@/stores/auth'
import { useImageStore } from '@/stores/imageStore'
import { useFilterStore } from '@/stores/filterStore'
import ItemList from '@/components/ItemList.vue'
import { ApiResponse, Item, Bookmark } from '@/types/types';

const authStore = useAuthStore()
const router = useRouter()
const bookmarkedItems = ref<Bookmark[]>([])
const boughtItems = ref<Item[]>([])
const reservedItems = ref<Item[]>([]);
const imageStore = useImageStore()
const user = ref<any>({})
const showModal = ref(false)
const isUploading = ref(false)
const errorMessage = ref('')


const filterStore = useFilterStore()

const hover = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)
const defaultProfileImage = '/images/profilePage/profile-pic.jpg'

// Create a computed property to get the profile image source - focusing only on base64 data
const getProfileImageSrc = computed(() => {
  if (!user.value || !user.value.profileData || !user.value.profileDataType) {
    return defaultProfileImage
  }

  // Return base64 image data
  return `data:${user.value.profileDataType};base64,${user.value.profileData}`
})

const fetchBookmarks = async () => {
  try {
    if (authStore.user === null) {
      console.log("No user found in auth store");
      return;
    }
    const response = await bookmarkService.getCurrentUserBookmarks(authStore.user.id);
    console.log("Fetched bookmarks:", response);
    bookmarkedItems.value = response;
  } catch (error: any) {
    console.error('Error fetching bookmarks', error);
    errorMessage.value = error.message || 'Failed to fetch bookmarks';
  }
};

const fetchReservedItems = async () => {
  try {
    if (authStore.user && authStore.user.id) {
      // Use the filter store to get reserved items
      filterStore.filterReservedItemsByBuyerId(authStore.user.id);
      reservedItems.value = filterStore.itemsReserved || [];
      console.log("Reserved items:", reservedItems.value);
    }
  } catch (error) {
    console.error('Error fetching reserved items:', error);
  }
};

const navigateToItem = (itemId: number) => {
  router.push(`/item/${itemId}`);
};

const fetchBoughtItems = async () => {
  try {
    if (authStore.user && authStore.user.id) {
      boughtItems.value = filterStore.itemsBought || [];
      console.log("Bought items:", boughtItems.value);
    }
  } catch (error) {
    console.error('Error fetching bought items:', error);
  }
};

const limitedBoughtItems = computed(() => {
  return boughtItems.value.slice(0, 3);
});

const limitedPostedItems = computed(() => {
  return formattedPostedItems.value.slice(0, 3);
});

const limitedReservedItems = computed(() => {
  return formattedReservedItems.value.slice(0, 3);
});

// Add this function to navigate to all posts view
const goToAllUserPosts = () => {
  router.push('/user/posts');
};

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

const showModalFunc = () => {
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  errorMessage.value = ''
}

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


// Trigger the file input for updating profile picture
const triggerFileInput = () => {
  if (fileInput.value) {
    fileInput.value.click()
  }
}


const updateProfilePicture = async (event: Event) => {
  const target = event.target as HTMLInputElement
  if (!target.files?.length) return

  const file = target.files[0]
  const formData = new FormData()
  formData.append('image', file)
  formData.append('user', user.value.id.toString()) // Add user ID

  isUploading.value = true
  try {
    // Submit the new profile picture
    const apiResponse = await imageStore.updateProfilePicture(formData)

    // Type the response explicitly
    const response = apiResponse as unknown as ApiResponse

    // Expected response containing base64 data
    if (response?.data?.profileData) {
      // Update local user data with new base64 image
      user.value = {
        ...user.value,
        profileData: response.data.profileData,
        profileDataType: response.data.profileDataType || 'image/jpeg'
      }

      // Also update auth store
      if (authStore.user) {
        await authStore.updateUser({
          ...authStore.user,
          profileData: response.data.profileData,
          profileDataType: response.data.profileDataType || 'image/jpeg'
        })
      }
    } else {
      // If the response doesn't include the expected data, fetch the full profile
      await fetchUserData()
    }
  } catch (error) {
    console.error('Error updating profile picture:', error)
  } finally {
    isUploading.value = false
  }
}

const handleSubmitfunc = async (formData: any) => {
  console.log('handleSubmitfunc triggered with:', formData)
  try {
    // Call your user service to update the profile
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

    // Close modal and show success message
    closeModal()
    // Add success message handling if needed
  } catch (error: any) {
    console.error('Error updating profile:', error)
    errorMessage.value = error.message || 'Failed to update profile'
  }
};

const formattedReservedItems = computed(() => {
  return reservedItems.value.map(item => ({
    ...item,
    imageUrl: item.imageUrl || '/placeholder-image.jpg',
    status: 'reserved'
  }));
});

const formattedPostedItems = computed<Item[]>(() => {
  return userPostedItems.value.filter(item =>
    (!item.archived &&
      item.status?.toLowerCase() !== 'sold')
  ).map(item => ({
    ...item
  }));
});

onMounted(async () => {
  window.scrollTo(0, 0);
  await authStore.checkAuth();
  console.log('Auth store token:', authStore.token);
  if (!authStore.token) {
    console.log("No token available, redirecting to login");
    await router.push('/login');
    return;
  }
  console.log('Auth store user:', authStore.user);
  if (authStore.user) {
    user.value = authStore.user;
    console.log('User data from auth store:', user.value);
    if (user.value.id) {
      console.log('User ID for filtering:', user.value.id);
      filterStore.filterItemsBySellerId(user.value.id);
      await fetchBoughtItems();
      await fetchReservedItems(); // Add this line

    }
  } else {
    await fetchUserData();
    console.log('User data fetched:', user.value);
    if (user.value?.id) {
      console.log('Filtering items by seller ID:', user.value.id);
      filterStore.filterItemsBySellerId(user.value.id)
      await fetchBoughtItems();
      await fetchReservedItems(); // Add this line

    }
  }

  await imageStore.fetchImages()
  await fetchBookmarks();

});

const userPostedItems = computed(() => filterStore.itemsBySeller)


</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Roboto', Arial, sans-serif;
  background: #f9f9f9;
  color: #333;
}

header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 30px;
  background: linear-gradient(to right, #2c3e50, #4a6572);
  color: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.app-name {
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.menu-icons {
  display: flex;
  gap: 15px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  border-bottom: 2px solid #eaeaea;
  padding-bottom: 8px;
}

.section-header h2 {
  font-size: 20px;
  color: #2c3e50;
  font-weight: 500;
}

.show-all-button {
  display: flex;
  align-items: center;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.2s;
}

.show-all-button:hover {
  background-color: #2980b9;
}

.show-all-button .material-icons {
  margin-right: 5px;
  font-size: 16px;
}

.user-content {
  display: flex;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  gap: 30px;
}

.content-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.items-section {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
}

.item-card {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  background: white;
}

.item-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.item-image {
  height: 140px;
  overflow: hidden;
  background-color: #f5f5f5;
  display: flex;
  align-items: center;
  justify-content: center;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-image {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #aaa;
  font-size: 14px;
}

.no-image .material-icons {
  font-size: 32px;
  margin-bottom: 5px;
}

.item-details {
  padding: 12px;
}

.item-details h3 {
  font-size: 16px;
  margin-bottom: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.price {
  font-weight: bold;
  color: #2c3e50;
}

.purchase-date {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
}

.profile-section {
  width: 300px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.profile-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
}

.edit-button, .logout-button {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.2s;
}

.edit-button {
  background-color: #3498db;
  color: white;
}

.edit-button:hover {
  background-color: #2980b9;
}

.logout-button {
  background-color: #f5f5f5;
  color: #333;
}

.logout-button:hover {
  background-color: #e0e0e0;
}

.material-icons {
  font-size: 18px;
  margin-right: 5px;
}

.image-wrapper {
  position: relative;
  width: 150px;
  height: 150px;
  border-radius: 50%;
  overflow: hidden;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.image-wrapper img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: filter 0.3s;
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
  background-color: rgba(0, 0, 0, 0.5);
  opacity: 0;
  transition: opacity 0.3s;
  cursor: pointer;
}

.edit-overlay .material-icons {
  font-size: 28px;
  margin: 0;
}

.image-wrapper:hover .edit-overlay {
  opacity: 1;
}

.loading-indicator {
  margin-top: 10px;
  color: #3498db;
  font-weight: bold;
  display: flex;
  align-items: center;
}

.loading-icon {
  animation: spin 1s infinite linear;
  margin-right: 5px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.profile-info {
  text-align: center;
  margin-bottom: 20px;
}

.profile-info h2 {
  font-size: 20px;
  margin-bottom: 5px;
}

.user-email, .user-name {
  color: #666;
  margin-bottom: 5px;
}

.stats-container {
  display: flex;
  justify-content: space-around;
  width: 100%;
  padding: 15px 0;
  border-top: 1px solid #eaeaea;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-count {
  font-size: 18px;
  font-weight: bold;
  color: #2c3e50;
}

.stat-label {
  font-size: 12px;
  color: #666;
}

.no-items-message {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px;
  color: #aaa;
  background: #f9f9f9;
  border-radius: 8px;
}

.no-items-message .material-icons {
  font-size: 48px;
  margin-bottom: 10px;
}

.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  backdrop-filter: blur(3px);
}

@media (max-width: 900px) {
  .user-content {
    flex-direction: column;
  }

  .profile-section {
    width: 100%;
    order: -1;
    margin-bottom: 20px;
  }

  .items-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  }
}
</style>
