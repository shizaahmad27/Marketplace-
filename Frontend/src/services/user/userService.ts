import BaseService from "../baseService";
import type { User, AuthResponse } from "@/types/types";

class UserService extends BaseService {
  constructor() {
    super('auth');
  }

  async register(userData: { email: string; password: string }): Promise<AuthResponse> {
    try {
      const response = await this.post("signIn", userData);
      // Return response data (or the whole response if data property is missing)
      return response.data || response;
    } catch (error: any) {
      throw new Error(error.response?.data?.message || "Registrering feilet");
    }
  }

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

  async updateUserProfile(userData: any) {
    console.log('Updating user profile with:', userData);
    const response = await this.put('profile', userData);
    console.log('User profile updated successfully:', response);
    return response;
  }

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

  // Admin-specific methods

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
