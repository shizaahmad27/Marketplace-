// useAuthStore.ts
import { defineStore } from "pinia";
import userService from "@/services/user/userService";
import type { User, AuthResponse } from "@/types/types";

export const useAuthStore = defineStore("auth", {
  state: () => ({
    user: null as User | null,
    token: localStorage.getItem("token") || "",
    isAuthenticated: !!localStorage.getItem("token"),
    is2FARequired: false,
    isResetCodeVerified: false,
    authError: null as string | null,
    authLoading: false,
    authChecked: false,
    verified2fa: false,
    username: null as string | null,
  }),

  actions: {
    // Register a new user
    async register(userData: { email: string; password: string }): Promise<AuthResponse> {
      this.authLoading = true;
      this.authError = null;

      try {
        const response = await userService.register(userData);
        return response;
      } catch (error: any) {
        this.authError = error.message || "Registrering feilet";
        throw error;
      } finally {
        this.authLoading = false;
      }
    },

    // Log in a user
    async login(credentials: { email: string; password: string }): Promise<AuthResponse> {
      this.authLoading = true;
      this.authError = null;

      try {
        const response = await userService.login(credentials);

        this.setAuthData(response.token, response.user);
        return response;
      } catch (error: any) {
        this.authError = error.message || "Innlogging feilet";
        throw error;
      } finally {
        this.authLoading = false;
      }
    },

    // Set authentication data
    setAuthData(token: string, user: User) {
      this.token = token;
      this.user = user;
      this.isAuthenticated = true;
      localStorage.setItem("token", token);
    },

    // Log out the user
    async logout() {
      // Optionally call a logout endpoint first
      // await userService.logout();

      this.clearAuthData();
    },

    // Clear all authentication data
    clearAuthData() {
      this.token = '';
      this.user = null;
      this.isAuthenticated = false;
      localStorage.removeItem("token");
    },

    // Check if the user is authenticated by validating the token
    async checkAuth(): Promise<void> {
      if (this.authChecked) return;

      this.authLoading = true;

      try {
        if (!this.token) {
          this.clearAuthData();
          return;
        }

        const userData = await userService.getUserProfile();
        this.user = userData;
        this.isAuthenticated = true;
      } catch (error: any) {
        console.error("Authentication check failed:", error);
        this.clearAuthData();
      } finally {
        this.authLoading = false;
        this.authChecked = true;
      }
    },
  },
});
