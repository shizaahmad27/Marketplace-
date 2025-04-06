// src/stores/userStore.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import type { User } from '@/types/types';
import { Role } from '@/types/types';
import userService from '@/services/user/userService';

export const useUserStore = defineStore('user', () => {
  // Reactive state
  const user = ref<User | null>(null);
  const token = ref<string | null>(localStorage.getItem('token'));
  const errorMessage = ref('');

  // Actions
  async function register(userData: any) {
    try {
      console.log('Attempting registration with:', userData);
      const response = await userService.register(userData);
      // Assuming response.data contains the user details:
      user.value = response.user;
      console.log('Registration successful:', response);
    } catch (error: any) {
      errorMessage.value = error.message;
      console.error('Registration error:', error);
    }
  }


  async function login(credentials: { email: string; password: string }) {
    try {
      console.log('Attempting login with:', credentials);
      const response = await userService.login(credentials);

      // Store token
      token.value = response.token;
      localStorage.setItem('token', response.token);

      // Store user data
      user.value = response.user;

      // Additionally store user ID in localStorage
      if (user.value && user.value.id) {
        localStorage.setItem('userId', user.value.id.toString());
        console.log('User ID stored:', user.value.id);
      }

      console.log('Login successful. Token set:', response.token);
      console.log('Login response user:', response.user);

    } catch (error: any) {
      errorMessage.value = error.message;
      console.error('Login error:', error);
    }
  }

  async function fetchUserData() {
    try {
      console.log('Fetching user profile data...');
      const response = await userService.getUserProfile();
      user.value = response.user;
      console.log('Fetched user profile:', response);
    } catch (error: any) {
      errorMessage.value = error.message;
      console.error('Error fetching user profile:', error);
    }
  }

  async function logout() {
    try {
      console.log('Attempting logout...');
      await userService.logout();
      user.value = null;
      token.value = null;
      localStorage.removeItem('token');
      console.log('Logout successful.');
      localStorage.removeItem('userId');
    } catch (error: any) {
      errorMessage.value = error.message;
      console.error('Logout error:', error);
    }
  }

  function setUser(newUser: User) {
    console.log('Setting user in store:', newUser);
    user.value = newUser;
  }

  function setToken(newToken: string) {
    console.log('Setting token in store:', newToken);
    token.value = newToken;
    localStorage.setItem('token', newToken);
  }

  function isAdmin(): boolean {
    return user.value?.role === Role.ADMIN;
  }

  async function deleteUser() {
    try {
      console.log('Attempting to delete user...');
      await userService.deleteUser(); // Assuming you have a deleteUser API endpoint
      user.value = null;
      token.value = null;
      localStorage.removeItem('token');
      localStorage.removeItem('userId');
      console.log('User deleted successfully.');
    } catch (error: any) {
      errorMessage.value = error.message;
      console.error('Error deleting user:', error);
    }
  }

  return {
    user,
    token,
    errorMessage,
    register,
    login,
    fetchUserData,
    logout,
    setUser,
    setToken,
    isAdmin,
    deleteUser,
  };
});
