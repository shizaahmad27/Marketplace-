/**
 * Defines the Pinia store for managing categories.
 * Includes functionality for fetching, adding, deleting, and retrieving categories by slug.
 */

import { defineStore } from "pinia";
import userService from "@/services/user/userService";
import type { User, AuthResponse } from "@/types/types";

/**
 * Authentication store for managing user state, login, registration,
 * token handling, and profile fetching using Pinia.
 */
export const useAuthStore = defineStore("auth", {
  /**
   * The state of the auth store.
   */
  state: () => ({
    user: null as User | null,
    token: localStorage.getItem("token") || "",
    isAuthenticated: !!localStorage.getItem("token"),
    authError: null as string | null,
    authLoading: false,
    authChecked: false,
  }),

  actions: {
    /**
     * Registers a new user.
     *
     * @param userData - The payload required to register a user
     * @returns AuthResponse A promise resolving to the authentication response
     * @throws Error Will throw an error if registration fails
     */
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

    /**
     * Logs in a user with given credentials and fetches the user profile.
     *
     * @param credentials - An object containing email and password
     * @returns AuthResponse A promise resolving to the authentication response
     * @throws Error Will throw if login fails or the token is not received
     */
    async login(credentials: { email: string; password: string }): Promise<AuthResponse> {
      this.authLoading = true;
      try {
        console.log("Attempting login with credentials:", credentials);
        const response = await userService.login(credentials);

        if (response && response.token) {
          this.token = response.token;
          this.isAuthenticated = true;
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

    /**
     * Logs out the current user by clearing state and local storage.
     */
    async logout(): Promise<void> {
      try {
        console.log("Logging out user...");
        this.user = null;
        this.token = "";
        this.isAuthenticated = false;

        localStorage.removeItem("token");

        console.log("Redirecting to login page...");
        console.log("Logout successful");
      } catch (error) {
        console.error("Error during logout:", error);
      }
    },

    /**
     * Checks authentication state based on token in localStorage.
     * If token exists, tries to fetch user profile.
     */
    async checkAuth(): Promise<void> {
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

    /**
     * Fetches the authenticated user's profile using the current token.
     * Sets user data or logs out if the request fails.
     */
    async fetchUserProfile(): Promise<void> {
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

    /**
     * Updates the current user data in the state.
     * @param userData - The new user data to set
     */
    async updateUser(userData: any): Promise<void> {
      this.user = userData;
    }
  },
});
