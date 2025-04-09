// src/stores/userStore.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import type { User } from '@/types/types';
import { Role } from '@/types/types';
import userService from '@/services/user/userService';

/**
 * Store for managing user authentication, profile data, and admin functions
 * @returns Object Pinia store with state and actions for user management
 */
export const useUserStore = defineStore('user', () => {
  // Reactive state
  /**
   * Current authenticated user
   */
  const user = ref<User | null>(null);

  /**
   * Authentication token
   */
  const token = ref<string | null>(localStorage.getItem('token'));

  /**
   * Error message for authentication operations
   */
  const errorMessage = ref('');

  /**
   * Collection of all users (for admin functionality)
   */
  const allUsers = ref<User[]>([]);

  // Actions
  /**
   * Registers a new user
   * @param userData - User registration data
   */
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

  /**
   * Authenticates a user with email and password
   * @param credentials - User login credentials
   */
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

  /**
   * Fetches the current user's profile data
   */
  async function fetchUserData() {
    try {
      console.log('Fetching user profile data...');
      const response = await userService.getUserProfile();
      user.value = response;
      console.log('Fetched user profile:', response);
    } catch (error: any) {
      errorMessage.value = error.message;
      console.error('Error fetching user profile:', error);
    }
  }

  /**
   * Logs out the current user
   */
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

  /**
   * Sets the current user
   * @param newUser - User data to set
   */
  function setUser(newUser: User) {
    console.log('Setting user in store:', newUser);
    user.value = newUser;
  }

  /**
   * Sets the authentication token
   * @param newToken - Token to set
   */
  function setToken(newToken: string) {
    console.log('Setting token in store:', newToken);
    token.value = newToken;
    localStorage.setItem('token', newToken);
  }

  /**
   * Checks if the current user has admin role
   * @returns boolean True if user is an admin
   */
  function isAdmin(): boolean {
    return user.value?.role === Role.ADMIN;
  }

  /**
   * Deletes a user account
   * @param userId - ID of the user to delete
   */
  async function deleteUser(userId: number) {
    try {
      console.log('Attempting to delete user...');
      console.log('User ID to delete:', userId);
      await userService.deleteUser(userId); // Assuming you have a deleteUser API endpoint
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

  // New admin functions

  /**
   * Fetches all users (admin function)
   * @returns User[] Array of all users
   * @throws Error If fetching fails
   */
  async function fetchAllUsers(): Promise<User[]> {
    try {
      console.log('Fetching all users...');
      const response = await userService.getAllUsers();
      allUsers.value = response;
      console.log('Fetched all users:', response);
      return response;
    } catch (error: any) {
      errorMessage.value = error.message;
      console.error('Error fetching all users:', error);
      throw error;
    }
  }

  /**
   * Promotes a user to admin role (admin function)
   * @param userId - ID of the user to promote
   * @throws Error If promotion fails
   */
  async function makeUserAdmin(userId: number): Promise<void> {
    try {
      console.log('Making user admin with ID:', userId);
      await userService.makeUserAdmin(userId);
      console.log('User made admin successfully');

      // Update the local state
      const index = allUsers.value.findIndex(u => u.id === userId);
      if (index !== -1) {
        allUsers.value[index] = {
          ...allUsers.value[index],
          role: Role.ADMIN
        };
      }
    } catch (error: any) {
      errorMessage.value = error.message;
      console.error('Error making user admin:', error);
      throw error;
    }
  }

  return {
    user,
    token,
    errorMessage,
    allUsers,
    register,
    login,
    fetchUserData,
    logout,
    setUser,
    setToken,
    isAdmin,
    deleteUser,
    fetchAllUsers,
    makeUserAdmin
  };
});
