// src/stores/useAuthStore.ts
import { defineStore } from "pinia";
import userService from "@/services/user/userService";
import type { User, AuthResponse } from "@/types/types";

export const useAuthStore = defineStore("auth", {
  state: () => ({
    user: null as User | null,
    token: localStorage.getItem("token") || "",
    isAuthenticated: !!localStorage.getItem("token"),
    authError: null as string | null,
    authLoading: false,
    authChecked: false,
  }),

  actions: {
    async register(userData: any): Promise<AuthResponse> {
      this.authLoading = true;
      try {
        console.log("Attempting registration with:", userData);
        const response = await userService.register(userData);
        console.log("Registration successful:", response);
        return response;
      } catch (error: any) {
        this.authError = error.message;
        console.error("Registration error:", error);
        throw error;
      } finally {
        this.authLoading = false;
      }
    },

    async login(credentials: { email: string; password: string }): Promise<AuthResponse> {
      this.authLoading = true;
      try {
        console.log("Attempting login with credentials:", credentials);
        const response = await userService.login(credentials);
        // Expecting token in the response
        if (response && response.token) {
          localStorage.setItem("token", response.token);
          this.token = response.token;
          this.isAuthenticated = true;
          console.log("Login successful, token stored:", response.token);
          await this.fetchUserProfile();

          if (this.user && this.user.id != null) {
            localStorage.setItem("userId", this.user.id.toString());
            console.log("User ID stored:", this.user.id);
          }

        } else {
          console.warn("No token received from login response:", response);
          throw new Error("Login succeeded, but token is missing.");
        }

        return response;
      } catch (error: any) {
        this.authError = error.message;
        console.error("Login error:", error);
        this.isAuthenticated = false;
        this.token = "";
        localStorage.removeItem("token");
        throw error;
      } finally {
        this.authLoading = false;
      }
    },

    async logout() {
      try {
      console.log("Logging out user...");
      this.user = null;
      this.token = "";
      this.isAuthenticated = false;

      localStorage.removeItem("token");

      console.log("Redirecting to login page...");
      console.log("Logout successful");
    } catch (error) {
      console.error('Error during logout:', error);
    }
  },

    async checkAuth() {
      this.authChecked = true;
      const token = localStorage.getItem("token");
      console.log("Token in checkAuth:", token);
      if (token) {
        this.token = token;
        this.isAuthenticated = true;
        await this.fetchUserProfile();
      } else {
        this.isAuthenticated = false;
        this.user = null;
      }
    },

    async fetchUserProfile() {
      if (!this.token) {
        console.warn("No token available, can't fetch profile");
        this.user = null;
        this.isAuthenticated = false;
        return;
      }
      try {
        console.log("Fetching user profile...");
        const userData = await userService.getUserProfile();
        this.user = userData;
        console.log("Fetched user profile successfully:", userData);
        this.isAuthenticated = true;
      } catch (error: any) {
        console.error("Error fetching user profile:", error);
        this.authError = error.message;
        this.logout();
      }
    },
   async updateUser(userData: any) {
      this.user = userData;
    }
  },
});
