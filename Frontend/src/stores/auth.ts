import { defineStore } from "pinia";
import api from "@/services/api/api.ts";
import userService from "@/services/user/userService.ts";

interface User {
  name: string;
  email: string;
}

interface AuthResponse {
  token: string;
  user: User;
}

export const useAuthStore = defineStore("auth", {
  state: () => ({
    user: null as User | null,
    token: localStorage.getItem("token") || null,
    isAuthenticated: false,
    is2FARequired: false, // State to indicate if 2FA is required
    isResetCodeVerified: false,
    userData: null,
    authError: null,
    authChecked: false,
    verified2fa: false,
    tempUsername: null,
    username: null,
  }),

  actions: {
    async register(userData: { name: string; email: string; password: string }) {
      try {
        const response = await api.post<AuthResponse>("/register", userData);
        return response.data;
      } catch (error: any) {
        this.authError = error;
        throw error.response?.data?.message || "Registrering feilet";
      }
    },

    async login(credentials: { email: string; password: string }): Promise<boolean> {
      try {
        const response = await api.post<AuthResponse>("/login", credentials);
        this.token = response.data.token;
        localStorage.setItem("token", this.token);
        this.isAuthenticated = true;
        this.user = response.data.user;
        return true;
      } catch (error: any) {
        throw error.response?.data?.message || "Innlogging feilet";
      }
    },

    logout() {
      this.token = null;
      this.user = null;
      this.isAuthenticated = false;
      localStorage.removeItem("token");
    },

    /**
     * Checks if the user is authenticated.
     * @returns {Promise<void>}
     */
    async checkAuth(): Promise<void> {
      try {
        if (!this.token) {
          this.isAuthenticated = false;
          this.userData = null;
          return;
        }

        this.userData = await userService.getUserProfile(this.token);
        this.isAuthenticated = true;
      } catch (error: any) {
        this.isAuthenticated = false;
        this.userData = null;
        console.error('checkAuth failed:', error);
      }
    }
  }
});
