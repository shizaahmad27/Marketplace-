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
            <button
              class="admin-button"
              v-if="isUserAdmin"
              @click="goToAdminPage"
            >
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
          <!-- Profile Sidebar Section - Moved to top on mobile -->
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
                  <span class="stat-count">{{ formattedPostedItems.length }}</span>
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
                  <h2>{{ t('profile.sections.ratings') || 'Ratings & Reviews' }}</h2>
                </div>

                <div v-if="loadingRatings" class="loading-ratings">
                  <span class="material-icons loading-icon">sync</span> Loading ratings...
                </div>

                <div v-else-if="userRatings.length === 0" class="no-items-message">
                  <span class="material-icons">star_border</span>
                  <p>{{ t('profile.emptyStates.noRatings') || 'No ratings yet' }}</p>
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
                      <div class="rating-count">{{ ratingSummary.totalRatings }} ratings</div>
                    </div>
                  </div>

                  <div class="rating-list">
                    <div
                      v-for="rating in userRatings"
                      :key="rating.id"
                      class="rating-item"
                    >
                      <div class="rating-header">
                        <RatingStars
                          :rating="rating.score"
                          :showCount="false"
                          :selectable="false"
                        />
                        <div class="rating-date">{{ formatDate(rating.ratingDate) }}</div>
                      </div>
                      <div class="rating-comment" v-if="rating.comment">
                        {{ rating.comment }}
                      </div>
                      <div class="rating-buyer">
                        by {{ rating.buyer.username }}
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
              <div class="scrollable-container">
                <ItemList :items="limitedPostedItems" :showStatusIndicators="true"  :showPagination="false"   class="profile-item-list"
                />
              </div>

              <div class="items-container">
                <div v-if="formattedPostedItems.length === 0" class="no-items-message">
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
                <div v-else class="scrollable-container">
                  <ItemList :items="limitedBookmarkedItems" :showStatusIndicators="true"  :showPagination="false" />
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
                <div v-else class="scrollable-container">
                  <ItemList :items="limitedBoughtItems" :showStatusIndicators="true"  :showPagination="false"  />
                </div>
              </div>
            </div>

            <!-- Reserved Items Section -->
            <div class="items-section">
              <div class="section-header">
                <h2>{{ t('profile.sections.reservedItems') }}</h2>
              </div>
              <div class="items-container">
                <div v-if="reservedItems.length === 0" class="no-items-message">
                  <span class="material-icons">shopping_bag</span>
                  <p>{{ t('profile.emptyStates.noReservedItems') }}</p>
                </div>
                <div v-else class="scrollable-container">
                  <ItemList :items="limitedReservedItems" :showStatusIndicators="true"  :showPagination="false" />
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
  <script setup lang="ts">
  import { onMounted, ref, computed, watch} from 'vue'
  import { useRouter } from 'vue-router'
  import userService from '@/services/user/userService'
  import {bookmarkService} from '@/services/bookmark/bookmarkService'
  import EditUserProfileComponent from '@/components/userProfile/EditUserProfileComponent.vue'
  import { useAuthStore } from '@/stores/auth'
  import { useImageStore } from '@/stores/imageStore'
  import { useUserStore } from '@/stores/userStore'
  import { useFilterStore } from '@/stores/filterStore'
  import ItemList from '@/components/ItemList.vue'
  import { ApiResponse, Item } from '@/types/types';
  import { useItemStore } from '@/stores/itemStore'
  import {useI18n} from "vue-i18n";
  import RatingStars from '@/components/rating/RatingStars.vue';
  import { useRatingStore } from '@/stores/ratingStore';

  const itemStore = useItemStore()
  const authStore = useAuthStore()
  const router = useRouter()
  const bookmarkedItems = ref<Item[]>([]);
  const boughtItems = ref<Item[]>([])
  const reservedItems = ref<Item[]>([]);
  const imageStore = useImageStore()
  const userStore = useUserStore()
  const user = ref<any>({})
  const showModal = ref(false)
  const isUploading = ref(false)
  const errorMessage = ref('')
  const imageUpdateKey = ref(0)
  const { t } = useI18n()

  const filterStore = useFilterStore()
  const ratingStore = useRatingStore();
  const userRatings = ref<any[]>([]);
  const ratingSummary = ref<{ averageRating: number, totalRatings: number }>({
    averageRating: 0,
    totalRatings: 0
  });
  const loadingRatings = ref(false);
  const hover = ref(false)
  const fileInput = ref<HTMLInputElement | null>(null)
  const defaultProfileImage = '/images/profilePage/profile-pic.jpg'

  const isMenuOpen = ref(false);


  const formatDate = (dateString: string) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric'
    });
  };

  const fetchUserRatings = async () => {
    if (!user.value?.id) return;

    loadingRatings.value = true;
    try {
      userRatings.value = await ratingStore.fetchSellerRatings(user.value.id);
      ratingSummary.value = await ratingStore.fetchRatingSummary(user.value.id);
    } catch (error) {
      console.error('Error fetching user ratings:', error);
    } finally {
      loadingRatings.value = false;
    }
  };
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


  // Update the fetchBookmarkedItems function
  const fetchBookmarkedItems = async () => {
    try {
      // Get the bookmarks data from service
      const bookmarks = await bookmarkService.getUserBookmarks();
      console.log("Raw bookmarks data:", bookmarks);

      // Extract the actual items from bookmarks
      const bookmarkedItemIds = bookmarks.map(bookmark =>
        bookmark.item?.id || bookmark.itemId
      ).filter(id => id !== undefined);

      // Filter the itemStore.items to only include bookmarked items
      bookmarkedItems.value = itemStore.items.filter((item: Item) =>
        bookmarkedItemIds.includes(item.id)
      );

      console.log("Processed bookmarked items:", bookmarkedItems.value);
    } catch (error) {
      console.error('Error fetching bookmarked items:', error);
      bookmarkedItems.value = [];
    }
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
    return boughtItems.value.slice(0, 4);
  });

  const limitedPostedItems = computed(() => {
    return formattedPostedItems.value.slice(0, 4);
  });

  const limitedReservedItems = computed(() => {
    return formattedReservedItems.value.slice(0, 4);
  });

  const limitedBookmarkedItems = computed(() => {
    return bookmarkedItems.value.slice(0, 4);
  });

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

  const fileToBase64 = (file: File): Promise<string> => {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = () => {
        if (typeof reader.result === 'string') {
          const base64Data = reader.result.split(',')[1];
          resolve(base64Data);
        } else {
          reject(new Error('Failed to convert file to base64'));
        }
      };
      reader.onerror = error => reject(error);
    });
  };

  const updateProfilePicture = async (event: Event) => {
    const target = event.target as HTMLInputElement;
    if (!target.files?.length) return;

    const file = target.files[0];

    const maxSizeInMB = 10;
    const fileSizeInMB = file.size / (1024 * 1024);

    if (fileSizeInMB > maxSizeInMB) {
      alert(`File size exceeds ${maxSizeInMB}MB. Please select a smaller image.`);
      if (fileInput.value) fileInput.value.value = '';
      return;
    }

    isUploading.value = true;

    try {
      // 1. Convert file to base64 directly in the browser
      const base64Data = await fileToBase64(file);
      const mimeType = file.type;

      // 2. Update the UI immediately with the local base64 data
      // This gives instant feedback to the user
      user.value = {
        ...user.value,
        profileData: base64Data,
        profileDataType: mimeType
      };

      // Force component to re-render
      imageUpdateKey.value++;

      // 3. In parallel, send the update to the server
      const formData = new FormData();
      formData.append('image', file);
      formData.append('user', user.value.id.toString());

      // Send to server but don't wait for the response to update UI
      imageStore.updateProfilePicture(formData)
        .then((response: unknown) => {
          console.log('Server confirmed profile picture update:', response);

          // Try to cast response to ApiResponse if it's an object
          if (response && typeof response === 'object') {
            // Cast to ApiResponse
            const apiResponse = response as ApiResponse;

            // Check if it has the expected structure
            if (apiResponse.data?.profileData &&
              apiResponse.data.profileData !== base64Data) {

              user.value = {
                ...user.value,
                profileData: apiResponse.data.profileData,
                profileDataType: apiResponse.data.profileDataType || mimeType
              };
              imageUpdateKey.value++;
            }
          }

          // Update auth store regardless
          if (authStore.user) {
            authStore.updateUser({
              ...authStore.user,
              profileData: user.value.profileData,
              profileDataType: user.value.profileDataType
            });
          }
        })
        .catch(error => {
          console.error('Server error when updating profile picture:', error);
        });

    } catch (error) {
      console.error('Error processing profile picture:', error);
    } finally {
      isUploading.value = false;
      if (fileInput.value) fileInput.value.value = '';
    }
  };

  // 3. Add a watch to make sure the imageUpdateKey triggers a re-render

  watch(() => imageUpdateKey.value, (newVal) => {
    console.log('imageUpdateKey changed to:', newVal);
    // The watch itself helps ensure reactivity
  });

  const unavailableItems = computed(() => {
    // Find items that user is interested in but are sold or reserved by others
    return itemStore.items
      .filter(item => {
        // Check if user is not the owner
        const userId = userStore.user?.id || parseInt(localStorage.getItem('userId') || '0');
        const isNotOwner = item.seller?.id !== userId;

        // Check if item is in user's bookmarks
        const isBookmarked = bookmarkedItems.value.some(bookmarkedItem => bookmarkedItem.id === item.id);

        // Check if item is sold or reserved
        const isUnavailable = item.status === 'SOLD' || item.status === 'RESERVED';

        // Include in unavailable if it's bookmarked, not owned by user, and unavailable
        return isBookmarked && isNotOwner && isUnavailable;
      })
      .map(item => ({
        ...item,
        statusLabel: item.status === 'SOLD' ? 'Sold' : 'Reserved'
      }));
  });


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
      status: 'RESERVED',
      // These properties ensure the item is correctly identified as reserved by the current user
      reserver: { id: authStore.user?.id },
      reserved_by: authStore.user?.id,
      reservedById: authStore.user?.id,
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
        await fetchReservedItems();
        await fetchBookmarkedItems();
        await fetchUserRatings();


      }
    } else {
      if (!user.value?.profileData && user.value.id) {
        await fetchUserData();
        imageUpdateKey.value = 1;
      }    console.log('User data fetched:', user.value);

      if (user.value?.id) {
        console.log('Filtering items by seller ID:', user.value.id);
        filterStore.filterItemsBySellerId(user.value.id)
        await fetchBoughtItems();
        await fetchReservedItems();
        await fetchBookmarkedItems();
        await fetchUserRatings();

      }
    }

    await imageStore.fetchImages()
  });

  const userPostedItems = computed(() => filterStore.itemsBySeller)
  </script>

  <style scoped>
  * {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
  }
  .rating-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
    max-height: 200px; /* Set a max height */
    overflow-y: auto; /* Enable vertical scrolling */
    padding-right: 8px; /* Add some padding for the scrollbar */
  }

  /* Add a custom scrollbar for better aesthetics */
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
  }.rating-list {
     position: relative;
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
  .profile-page {
    font-family: 'Roboto', Arial, sans-serif;
    background: #f5f7fa;
    color: #333;
    min-height: 100vh;
  }

  /* Header Styling */
  .app-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px 30px;
    background: linear-gradient(to right, #2c3e50, #4a6572);
    color: white;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
    position: sticky;
    top: 12%;
    border-radius: 15px;
    width: 100%;
    z-index: 1000;
  }

  .app-name {
    font-size: 22px;
    font-weight: 600;
    letter-spacing: 0.5px;
  }

  .nav-actions {
    display: flex;
    align-items: center;
  }

  .menu-icons {
    display: flex;
    gap: 15px;
  }

  /* Buttons */
  .edit-button, .logout-button, .admin-button, .show-all-button {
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

.admin-button{
  background-color: #3498db;
  color: white;
}

.admin-button:hover {
  background-color: #7fc3f1;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  color: black;
}

  .material-icons {
    font-size: 18px;
    margin-right: 6px;
  }

  /* Main Container */
  .main-container {
    width: 100%;
    margin-top: 1%;
    max-width: 1400px;
    padding: 20px;
  }

  .user-content {
    display: flex;
    gap: 30px;
    position: relative;

  }

  /* Section Headers */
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

  .ratings-section {
    margin-top: 30px;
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

  .rating-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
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

  /* Profile Section */
  .profile-section {
    width: 320px;
    flex-shrink: 0;
    background: white;
    border-radius: 12px;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
    overflow: hidden;
    transition: all 0.3s ease;
    height: fit-content;
    position: sticky;
    top: 23%;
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

  @keyframes spin {
    0% { transform: rotate(0deg); }
    100% { transform: rotate(360deg); }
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

  .user-email, .user-name {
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

  /* Content Section */
  .content-section {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 30px;
    min-width: 0;
    z-index: 1;
    overflow-y: auto;
    padding-right: 15px;
    height: calc(100vh - 180px);
    padding-bottom: 50px;
  }

  .items-section {
    background: white;
    border-radius: 12px;
    padding: 25px;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
    transition: all 0.3s ease;
  }

  .items-section:hover {
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
  }

  /* Better container for items to handle overflow */
  .items-container {
    position: relative;
  }

  .scrollable-container {
    overflow-x: auto;
    overflow-y: hidden;
    padding-bottom: 10px; /* Space for potential scrollbar */
    margin: 0 -10px; /* Negative margin to offset padding on item-grid */
  }

  .items-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
    gap: 20px;
    padding: 0 10px; /* Padding to prevent items touching the edge */
  }

  .item-card {
    border-radius: 10px;
    overflow: hidden;
    box-shadow: 0 4px 10px rgba(0, 0, 0, 0.06);
    cursor: pointer;
    transition: all 0.25s ease;
    background: white;
    height: 100%;
    display: flex;
    flex-direction: column;
  }

  .item-card:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  }

  .item-image {
    height: 160px;
    overflow: hidden;
    background-color: #f7f9fc;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .item-image img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    transition: transform 0.3s ease;
  }

  .item-card:hover .item-image img {
    transform: scale(1.05);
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
    font-size: 38px;
    margin-bottom: 8px;
  }

  .item-details {
    padding: 15px;
    flex-grow: 1;
  }

  .item-details h3 {
    font-size: 16px;
    margin-bottom: 8px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    color: #2c3e50;
  }

  .price {
    font-weight: bold;
    color: #3498db;
    font-size: 16px;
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

  /* Modal */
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

  /* Profile banner */
  .profile-banner {
    background: linear-gradient(135deg, #3498db, #2c3e50);
    color: white;
    padding: 40px 30px;
    text-align: center;
    margin-bottom: 30px;
    border-radius: 0 0 15px 15px;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  }

  .profile-banner h1 {
    font-size: 32px;
    margin-bottom: 10px;
  }

  /* Responsive Design */
  @media (max-width: 1100px) {
    .user-content {
      flex-direction: column;
    }

    .profile-section {
      width: 100%;
      position: static;
      margin-bottom: 30px;

      flex-shrink: 0;
      overflow-y: auto;
    }

    .items-grid {
      grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    }
  }

  @media (max-width: 768px) {
    .app-header {
      padding: 12px 15px;
      flex-direction: column;
      gap: 10px;
      text-align: center;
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

    .items-grid {
      grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
      gap: 15px;
    }

    .item-image {
      height: 130px;
    }
  }

  @media (max-width: 480px) {
    .menu-icons {
      flex-direction: column;
      gap: 10px;
      width: 100%;
    }

    .edit-button, .logout-button {
      width: 100%;
      justify-content: center;
    }

    .items-grid {
      grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
      gap: 10px;
    }

    .item-image {
      height: 110px;
    }

    .item-details {
      padding: 10px;
    }

    .item-details h3 {
      font-size: 14px;
    }

    .price {
      font-size: 14px;
    }
  }
  </style>
