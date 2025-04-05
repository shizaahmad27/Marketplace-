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
            <!-- Only show this button if user is an admin -->
          <button
            class="admin-button"
            v-if="isUserAdmin"
            @click="goToAdminPage"
          >
            <span class="material-icons">admin_panel_settings</span> Admin
          </button>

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
        <!-- Posts Section -->
        <div class="posts-section">
          <div class="section-header">
            <h2>Your posts</h2>
            <button class="show-all-button" @click="goToAllUserPosts">
              <span class="material-icons">visibility</span> Show All
            </button>
          </div>

          <div class="posts-grid">
            <div class="scrollable-container">
              <ItemList :items="limitedPostedItems" />
            </div>
          </div>


          <h2>Bookmarked posts</h2>
          <div class="posts-grid">
            <div v-if="bookmarkedItems.length === 0" class="no-bookmarks">
              <p>No bookmarks available</p>
            </div>
            <div
              v-for="(bookmark, index) in bookmarkedItems"
              :key="index"
              class="bookmark-item"
              @click="navigateToItem(bookmark.item.id)"
            >
              <div class="bookmark-image">
                <img v-if="bookmark.item.imageUrl" :src="bookmark.item.imageUrl" :alt="bookmark.item.name" />
                <div v-else class="no-image">No Image</div>
              </div>
              <div class="bookmark-details">
                <h3>{{ bookmark.item.name }}</h3>
                <p class="price">{{ bookmark.item.price }}kr</p>
              </div>
            </div>
          </div>
<!--          <h2>Bookmarked posts</h2>-->
<!--          <div class="posts-grid">-->
<!--            <div v-if="bookmarkedItems.length === 0" class="no-bookmarks">-->
<!--              <p>No bookmarks available</p>-->
<!--            </div>-->
<!--            <div-->
<!--              v-for="(bookmark, index) in bookmarkedItems"-->
<!--              :key="index"-->
<!--              class="bookmark-item"-->
<!--              @click="navigateToItem(bookmark.item.id)"-->
<!--            >-->
<!--              <div class="bookmark-image">-->
<!--                <img v-if="bookmark.item.imageUrl" :src="bookmark.item.imageUrl" :alt="bookmark.item.name" />-->
<!--                <div v-else class="no-image">No Image</div>-->
<!--              </div>-->
<!--              <div class="bookmark-details">-->
<!--                <h3>{{ bookmark.item.name }}</h3>-->
<!--                <p class="price">{{ bookmark.item.price }}kr</p>-->
<!--              </div>-->
<!--            </div>-->
<!--          </div>-->
        </div>

        <!-- Profile Sidebar Section -->
        <aside class="profile-section">
          <div>
            <div class="image-wrapper" @mouseover="hover = true" @mouseleave="hover = false">
              <img class="img" :src="getProfileImageSrc" alt="Profile" @click="triggerFileInput" />
              <div class="edit-overlay" v-show="hover && !isUploading" @click="triggerFileInput">
                Edit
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
            <div v-if="isUploading" class="loading-indicator">Uploading...</div>
            <h2>Username: {{ user.username }}</h2>
            <p>Email: {{ user.email }}</p>
            <p>User details: {{ user.firstname }} {{ user.lastname }}</p>
          </div>
        </aside>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch, computed } from 'vue'
import { useRouter } from 'vue-router'
import userService from '@/services/user/userService'
import {bookmarkService} from '@/services/bookmark/bookmarkService'
import EditUserProfileComponent from '@/components/userProfile/EditUserProfileComponent.vue'
import { useAuthStore } from '@/stores/auth'
import { useImageStore } from '@/stores/imageStore'
import { useUserStore } from '@/stores/userStore'
import { useFilterStore } from '@/stores/filterStore'
import ItemList from '@/components/ItemList.vue' // Add this import


const authStore = useAuthStore()
const router = useRouter()
const bookmarkedItems = ref([]);
const imageStore = useImageStore()
const userStore = useUserStore()
const user = ref<any>({})
const showModal = ref(false)
const isUploading = ref(false)
const errorMessage = ref('')



const filterStore = useFilterStore()

const hover = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)
const defaultProfileImage = '/images/profilePage/profile-pic.jpg'

const isMenuOpen = ref(false);
const goToAdminPage = () => {
  router.push({ name: 'admin' });
  console.log('Admin button clicked, redirecting to admin page...')
  isMenuOpen.value = false;
};

const isUserAdmin = computed(() => {
  // Check both stores and the local user object
  return (
    userStore.isAdmin() ||
    authStore.user?.role === 'ADMIN' ||
    user.value?.role === 'ADMIN'
  )
})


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
    const response = await bookmarkService.getCurrentUserBookmarks(authStore.user.id);
    console.log("Fetched bookmarks:", response);
    bookmarkedItems.value = response;
  } catch (error) {
    console.error('Error fetching bookmarks', error);
    errorMessage.value = error.message || 'Failed to fetch bookmarks';
  }
};

const navigateToItem = (itemId: number) => {
  router.push(`/item/${itemId}`);
};
const limitedPostedItems = computed(() => {
  return formattedPostedItems.value.slice(0, 3);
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

// Fetch user profile data from the backend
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

// Function to update profile picture - simplified for base64 handling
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
    const response = await imageStore.updateProfilePicture(formData)

    // Expected response containing base64 data
    if (response && response.data && response.data.profileData) {
      // Update local user data with new base64 image
      user.value = {
        ...user.value,
        profileData: response.data.profileData,
        profileDataType: response.data.profileDataType || 'image/jpeg'
      }

      // Also update auth store
      if (authStore.user) {
        authStore.updateUser({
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

// Update the handleSubmitfunc in UserProfileView.vue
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
      authStore.updateUser({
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

const formattedPostedItems = computed(() => {
  return userPostedItems.value.map(item => ({
    id: item.id,
    title: item.name,
    price: item.price
  }));
});
onMounted(async () => {
  window.scrollTo(0, 0);
  await authStore.checkAuth();
  console.log('Auth store token:', authStore.token);
  if (!authStore.token) {
    console.log("No token available, redirecting to login");
    router.push('/login');
    return;
  }
  console.log('Auth store user:', authStore.user);
  if (authStore.user) {
    user.value = authStore.user;
    console.log('User data from auth store:', user.value);
    if (user.value.id) {
      console.log('User ID for filtering:', user.value.id);
      filterStore.filterItemsBySellerId(user.value.id);
    }
  } else {
    await fetchUserData();
    console.log('User data fetched:', user.value);
    if (user.value?.id) {
      console.log('Filtering items by seller ID:', user.value.id);
      filterStore.filterItemsBySellerId(user.value.id)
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
  font-family: Arial, sans-serif;
  background: #f4f4f4;
}

header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background: #888;
  color: white;
}

.app-name {
  font-size: 20px;
}

.menu-icons {
  display: flex;
  gap: 10px;
}
/* Add these styles */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.show-all-button {
  display: flex;
  align-items: center;
  background-color: #0056b3;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 8px 12px;
  cursor: pointer;
  font-size: 14px;
}

.show-all-button:hover {
  background-color: #003d82;
}

.show-all-button .material-icons {
  margin-right: 5px;
  font-size: 16px;
}
.user-content {
  display: flex;
  justify-content: space-between;
  padding: 20px;
}

.posts-section {
  width: 65%;
}

.posts-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-bottom: 20px;
}

.post {
  height: 80px;
  background: #ccc;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
}

.sold,
.unavailable {
  background: #888;
  color: white;
}

.profile-section {
  width: 30%;
  background: white;
  padding: 20px;
  border-radius: 8px;
  text-align: center;
}

.profile-photo {
  width: 100px;
  height: 100px;
  background: #ddd;
  border-radius: 50%;
  margin: 0 auto;
}

.edit-button {
  margin-top: 10px;
  padding: 8px 16px;
  background-color: #0056b3;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.edit-button:hover {
  background-color: rgb(94, 150, 214);
}
.admin-button{
  margin-top: 10px;
  padding: 8px 16px;
  background-color: #0056b3;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.admin-button:hover {
  background-color: rgb(94, 150, 214);
}

.logout-button {
  align-items: center;
  justify-content: center;
  gap: 8px;
  background-color: #f5f5f5;
  color: black;
  border: none;
  border-radius: 5px;
  padding: 10px 20px;
  font-size: 1.2rem;
  cursor: pointer;
}

.logout-button:hover {
  background-color: rgba(131, 131, 131, 0.8);
  transition: 0.3s;
}

.material-icons {
  font-size: 20px;
  vertical-align: middle;
  line-height: 1;
}

.image-wrapper {
  position: relative;
  width: 200px;
  height: 200px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: auto;
  border-radius: 50%;
  overflow: hidden;
}

.image-wrapper img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  transition: filter 0.3s;
}

.image-wrapper .edit-overlay {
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
  font-size: 1.2rem;
  border-radius: 50%;
}

.image-wrapper:hover .edit-overlay {
  opacity: 1;
}

.image-wrapper:hover img {
  filter: brightness(50%);
}

.loading-indicator {
  margin-top: 10px;
  color: #0056b3;
  font-weight: bold;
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
}
</style>
