// userService.ts
import BaseService from "../baseService";
import type { User, AuthResponse } from "@/types/types";

class UserService extends BaseService {
  constructor() {
    super('users');
  }

  // Register a new user
  async register(userData: { email: string; password: string }): Promise<AuthResponse> {
    try {
      const response = await this.post("/register", userData);
      return response;
    } catch (error: any) {
      throw new Error(error.response?.data?.message || "Registrering feilet");
    }
  }

  // Login a user
  async login(credentials: { email: string; password: string }): Promise<AuthResponse> {
    try {
      const response = await this.post("/login", credentials);
      return response;
    } catch (error: any) {
      throw new Error(error.response?.data?.message || "Innlogging feilet");
    }
  }

  // Fetch user profile
  async getUserProfile(): Promise<User> {
    const token = localStorage.getItem('token');
    if (!token) {
      throw new Error('Token er ikke tilgjengelig');
    }

    try {
      const response = await this.get('/profile', {
        headers: { Authorization: `Bearer ${token}` },
      });
      return response;
    } catch (error: any) {
      throw new Error(error.response?.data?.message || "Henting av profil feilet");
    }
  }

  // Update user profile
  async updateUserProfile(updatedUserData: User): Promise<User> {
    const token = localStorage.getItem('token');
    if (!token) {
      throw new Error('Brukeren er ikke autentisert');
    }

    try {
      const response = await this.put('/profile', updatedUserData, {
        headers: { Authorization: `Bearer ${token}` },
      });
      return response;
    } catch (error: any) {
      throw new Error(error.response?.data?.message || "Oppdatering av profil feilet");
    }
  }

  // Optional: Add a logout endpoint call if your API requires it
  async logout(): Promise<void> {
    const token = localStorage.getItem('token');
    if (!token) return;

    try {
      await this.post('/logout', {}, {
        headers: { Authorization: `Bearer ${token}` },
      });
    } catch (error) {
      console.error("Logout failed:", error);
      // Still proceed with local logout even if server logout fails
    }
  }
}

export default new UserService();
