<template>
  <div>
    <header>
      <div class="app-name">Your Profile</div>
      <nav>
        <div class="menu-icons">
          <button class="edit-button" @click="editProfile">Edit Profile</button>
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
          <div class="profile-photo"></div>
          <h3>{{ user.name }}</h3>
          <p>{{ user.details }}</p>
        </aside>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRouter } from "vue-router";
import userService from '@/services/user/userService';

const router = useRouter();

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
    const userData = await userService.getUserProfile();
    user.value = userData;
  } catch (error) {
    console.error('Error fetching user data', error);
  }
};

onMounted(fetchUserData);

const editProfile = () => {
  router.push('/edit-profile');
};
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
