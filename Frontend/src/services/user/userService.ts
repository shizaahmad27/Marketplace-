/**
 * @fileoverview Service for managing user authentication, profile management, and admin operations.
 */

import BaseService from "../baseService";
import type { User, AuthResponse } from "@/types/types";

/**
 * Service class for handling user-related operations.
 * Includes authentication, profile management, and admin functions.
 * @extends BaseService
 */
class UserService extends BaseService {
  /**
   * Creates a new UserService instance.
   * Initializes the base service with 'auth' endpoint.
   */
  constructor() {
    super('auth');
  }

  /**
   * Registers a new user account.
   *
   * @param userData - User registration data
   * @param userData.email - User's email address
   * @param userData.password - User's password
   * @returns Promise<AuthResponse> A promise that resolves to the authentication response
   * @throws Error If registration fails
   */
  async register(userData: { email: string; password: string }): Promise<AuthResponse> {
    try {
      const response = await this.post("signIn", userData);
      // Return response data (or the whole response if data property is missing)
      return response.data || response;
    } catch (error: any) {
      throw new Error(error.response?.data?.message || "Registrering feilet");
    }
  }

  /**
   * Authenticates a user with provided credentials.
   * Stores the received token in localStorage upon successful login.
   *
   * @param credentials - User login credentials
   * @param credentials.email - User's email address
   * @param credentials.password - User's password
   * @returns Promise<AuthResponse> A promise that resolves to the authentication response with token
   * @throws Error If login fails
   */
  async login(credentials: { email: string; password: string }): Promise<AuthResponse> {
    try {
      const response = await this.post("login", credentials);
      const responseData = response.data || response;
      console.log("Login response data:", responseData);
      if (responseData && responseData.token) {
        localStorage.setItem('token', responseData.token);
        console.log("Token saved in login:", responseData.token);
      } else {
        console.warn("No token received from login response:", responseData);
      }

      return responseData;
    } catch (error: any) {
      throw new Error(error.response?.data?.message || "Innlogging feilet");
    }
  }

  /**
   * Retrieves the current user's profile information.
   * Requires a valid token in localStorage.
   *
   * @returns Promise<User> A promise that resolves to the user profile data
   * @throws Error If the token is missing or profile fetch fails
   */
  async getUserProfile() {
    const token = localStorage.getItem('token');
    if (!token) {
      throw new Error("Token not available");
    }

    try {
      console.log('Fetching user profile...');
      const response = await this.get('profile');
      console.log('User profile fetched successfully:', response);
      return response;
    } catch (error) {
      console.error('Error fetching user profile:', error);
      throw error;
    }
  }

  /**
   * Updates the current user's profile information.
   *
   * @param userData - Updated user profile data
   * @returns Promise<User> A promise that resolves to the updated user profile
   * @throws Error If profile update fails
   */
  async updateUserProfile(userData: any) {
    console.log('Updating user profile with:', userData);
    const response = await this.put('profile', userData);
    console.log('User profile updated successfully:', response);
    return response;
  }

  /**
   * Logs out the current user.
   * Removes the auth token from localStorage.
   *
   * @returns Promise<void> A promise that resolves when logout is complete
   */
  async logout(): Promise<void> {
    const token = localStorage.getItem('token');
    if (!token) return;

    try {
      await this.post('logout', {}, {
        headers: { Authorization: `Bearer ${token}` },
      });
      console.log("Logout successful");
    } finally {
      localStorage.removeItem('token');
      console.log("Token removed from localStorage");
    }
  }

  /**
   * Deletes a user account.
   *
   * @param userId - The ID of the user to delete
   * @returns Promise<void> A promise that resolves when the user is deleted
   * @throws Error If user deletion fails
   */
  async deleteUser(userId: number): Promise<void> {
    try {
      console.log('Attempting to delete user with ID:', userId);
      const fullUrl = `${userId}`;
      console.log('Full delete URL:', fullUrl);

      const response = await this.delete(fullUrl);
      console.log("User deleted successfully:", response);
    } catch (error) {
      console.error("Error deleting user:", error);
      throw error;
    }
  }

  /**
   * Retrieves a list of all users (admin only).
   *
   * @returns Promise<User[]> A promise that resolves to an array of user objects
   * @throws Error If fetching users fails
   */
  async getAllUsers(): Promise<User[]> {
    try {
      console.log('Fetching all users (admin)...');
      const response = await this.get('users');
      console.log('All users fetched successfully:', response);
      return response;
    } catch (error) {
      console.error('Error fetching all users:', error);
      throw error;
    }
  }

  /**
   * Promotes a user to admin role (admin only).
   *
   * @param userId - The ID of the user to promote
   * @returns Promise<void> A promise that resolves when the user is promoted
   * @throws Error If role change fails
   */
  async makeUserAdmin(userId: number): Promise<void> {
    try {
      console.log('Making user admin with ID:', userId);

      const fullUrl = `${userId}/role`;
      // Check if this endpoint is correctly implemented on the backend
      await this.put(fullUrl, { role: 'ADMIN' });
      console.log('User made admin successfully');
    } catch (error) {
      console.error('Error making user admin:', error);
      throw error;
    }
  }
}

export default new UserService();
