// userService.ts - Corrected Version

import BaseService from "../baseService";
import type { User, AuthResponse } from "@/types/types";

class UserService extends BaseService {
  constructor() {
    super('auth');
  }

  async register(userData: { email: string; password: string }): Promise<AuthResponse> {
    try {
      const response = await this.post("signIn", userData);
      // Handle the response data as needed
      return response.data || response;
    } catch (error: any) {
      throw new Error(error.response?.data?.message || "Registrering feilet");
    }
  }

  async login(credentials: { email: string; password: string }): Promise<AuthResponse> {
    try {
      const response = await this.post("login", credentials);
      const responseData = response.data || response;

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

     // Your UserService constructor calls super('auth'), which sets the base URL to /api/auth
     // This is actually correct - we just need to use this.get() to build the correct URL
     const response = await this.get('profile');

     console.log('User profile fetched successfully:', response);
     return response;
   } catch (error) {
     console.error('Error fetching user profile:', error);
     throw error;
   }
 }

  async updateUserProfile(updatedUserData: User): Promise<User> {
    const token = localStorage.getItem('token');
    if (!token) {
      throw new Error('Brukeren er ikke autentisert');
    }

    try {
      const response = await this.put('profile', updatedUserData, {
        headers: { Authorization: `Bearer ${token}` },
      });
      console.log("User profile updated:", response.data || response);
      return response.data || response;
    } catch (error: any) {
      throw new Error(error.response?.data?.message || "Oppdatering av profil feilet");
    }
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
}

export default new UserService();
