<template>
  <div>
    <link href="https://fonts.googleapis.com/icon?family=Material+Icons" rel="stylesheet">
    <header>
      <div class="app-name">Your Profile</div>
      <nav>
        <div class="menu-icons">
          <button class="edit-button" @click="showModalFunc">
            <span class="material-icons">edit</span> Edit Profile</button>
          <button class="logout-button" @click="logout">
            <span class="material-icons">exit_to_app</span>
            Log out
          </button>
          <div v-if="showModal" class="modal-backdrop">
            <edit-user-profile-component
              @cancel="closeModal"
              @handleSubmit="handleSubmitfunc"
              :errorMessage="errorMessage"
            />
          </div>
        </div>
      </nav>
    </header>
    <main>
      <section class="user-content">
        <div class="posts-section">
          <h2>Your posts</h2>
          <div class="posts-grid">
            <div v-for="(post, index) in userPosts" :key="index" :class="['post', post.status]">
              {{ post.label }}
            </div>
          </div>
          <h2>Liked posts</h2>
          <div class="posts-grid">
            <div v-for="(post, index) in likedPosts" :key="index" :class="['post', post.status]">
              {{ post.label }}
            </div>
          </div>
        </div>
        <aside class="profile-section">
          <div>
            <div class="image-wrapper" @mouseover="hover = true" @mouseleave="hover = false">
              <img class="img" :src=" '/images/profilePage/profile-pic.jpg'" alt="Profile" @click="triggerFileInput"/>
              <div class="edit-overlay" v-show="hover && !isUploading" @click="triggerFileInput">Edit</div>
            </div>
            <input
              type="file"
              ref="fileInput"
              @change="updateProfilePicture"
              :disabled="isUploading"
              style="display: none;"
              accept="image/png, image/jpeg, image/gif, image/jpg"
            />
            <div v-if="isUploading" class="loading-indicator">Laster opp...</div>
            <h2>Username: </h2>
            <p>Email: </p>
            <p>User details: </p>
          </div>
        </aside>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import {onMounted, ref} from 'vue';
import {useRouter} from "vue-router";
import userService from '@/services/user/userService';
import EditUserProfileComponent from "@/components/userProfile/EditUserProfileComponent.vue";
import {useAuthStore} from "@/stores/auth";
const authStore = useAuthStore();
const fileInput = ref(null);
const hover = ref(false);
const router = useRouter();
const showModal = ref(false);
const isUploading = ref(false);
let errorOccurred = false;
const errorMessage = ref('');

const user = ref({ name: '', details: '' });
const userPosts = ref([
  { label: '', status: '' },
  { label: '', status: '' },
  { label: 'SOLD', status: 'sold' },
  { label: '', status: '' }
]);
const likedPosts = ref([
  { label: '', status: '' },
  { label: '', status: '' },
  { label: 'UNAVAILABLE', status: 'unavailable' }
]);

const fetchUserData = async () => {
  try {
    user.value = await userService.getUserProfile();
  } catch (error) {
    console.error('Error fetching user data', error);
  }
};

onMounted(fetchUserData);

const logout = async () => {
  await authStore.logout();
  await router.push('/');
};

const showModalFunc = () => {
  showModal.value = true;
}

const closeModal = () => {
  showModal.value = false;
  errorMessage.value = "";
};

onMounted(async () => {
  window.scrollTo(0, 0);
  await authStore.checkAuth();
  user.value = authStore.userData;
});

/*const updateProfilePicture = async (event) => {
  const file = event.target.files[0];
  if (!file) return;

  if (!file.type.startsWith('image/')) {
    return;
  }

  isUploading.value = true;
  try {
  } catch (error) {
    console.error('Error uploading the image:', error);
    isUploading.value = false;
  }
};*/

const triggerFileInput = () => {
  fileInput.value.click();
};


/*const handleSubmitfunc = async (formData) => {
  const {  currentPassword, newPassword } = formData;
  if (currentPassword && newPassword) {
    try{
      const response = await userService.changePassword(currentPassword, newPassword);
      if (response.status === 200) {
        errorMessage.value = "Password succesfully changed"
      } else {
        errorMessage.value = "Password succesfully changed"
        errorOccurred = true;
      }
    }
    catch (error) {
      errorMessage.value = "An error occurred: " + error.message;
      errorMessage.value = "Error changing password (try): " + error.message;
      errorOccurred = true;
    }
  }
  if (!errorOccurred) {
    closeModal();
    errorMessage.value = "";
  }
};*/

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

.circle {
  width: 30px;
  height: 30px;
  background: white;
  border-radius: 50%;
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

.sold, .unavailable {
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

.button-container {
  display: flex;
  gap: 20px;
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


</style>
