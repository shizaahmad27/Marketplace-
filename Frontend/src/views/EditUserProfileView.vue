<template>
  <header>
    <div class="app-name">Edit Your Profile</div>
    <nav>
      <div class="menu-icons">
      </div>
    </nav>
  </header>
  <div class="edit-profile-container">
    <h2>Edit Profile</h2>
    <form @submit.prevent="saveProfile">
      <div class="form-group">
        <label for="firstName">First Name</label>
        <input type="text" id="firstName" v-model="user.firstName" required />
      </div>

      <div class="form-group">
        <label for="lastName">Last Name</label>
        <input type="text" id="lastName" v-model="user.lastName" required />
      </div>

      <div class="form-group">
        <label for="username">Username</label>
        <input type="text" id="username" v-model="user.username" required />
      </div>

      <div class="form-group">
        <label for="email">Email</label>
        <input type="email" id="email" v-model="user.email" required />
      </div>

      <div class="form-group">
        <label for="password">Password</label>
        <input type="password" id="password" v-model="user.password" required />
      </div>

      <div class="form-group">
        <label for="profilePicture">Profile Picture</label>
        <input type="file" id="profilePicture" @change="handleFileUpload" />
      </div>

      <button type="submit">Save Changes</button>
    </form>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import userService from '@/services/user/userService';

const user = ref({
  firstName: '',
  lastName: '',
  username: '',
  email: '',
  password: '',
  profilePicture: null
});

const handleFileUpload = (event: Event) => {
  const fileInput = event.target as HTMLInputElement;
  if (fileInput.files) {
    user.value.profilePicture = fileInput.files[0];
  }
};

const saveProfile = async () => {
  try {
    await userService.updateUserProfile(user.value);
    alert('Profile updated successfully!');
  } catch (error) {
    console.error('Error updating profile:', error);
  }
};

onMounted(async () => {
  try {
    user.value = await userService.getUserProfile();
  } catch (error) {
    console.error('Error fetching user profile', error);
  }
});
</script>

<style scoped>
.edit-profile-container {
  max-width: 400px;
  margin: auto;
  padding: 20px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
}

.form-group {
  margin-bottom: 15px;
}

label {
  display: block;
  font-weight: bold;
}

input {
  width: 100%;
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

button {
  width: 100%;
  padding: 10px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

button:hover {
  background-color: #0056b3;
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
</style>
