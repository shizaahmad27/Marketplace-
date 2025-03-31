import { defineStore } from "pinia";
import BaseService from "@/services/baseService.ts";
import userService from "@/services/user/userService.ts";
import type { User } from "@/types/types";
import type { AuthResponse } from "@/types/types";


export const useAuthStore = defineStore("auth", {
  state: () => ({
    user: null as User | null,
    token: localStorage.getItem("token") || "",
    isAuthenticated: false,
    is2FARequired: false,
    isResetCodeVerified: false,
    userData: null,
    authError: null,
    authChecked: false,
    verified2fa: false,
    username: null,
  }),

  actions: {
    async register(userData: { email: string; password: string }) {
      try {
        const service = new BaseService("users");
        const response = await service.post("/register", userData);

        if (response.message === "Registration initiated successfully.") {
          return response;
        } else {
          throw new Error("Registrering feilet");
        }
      } catch (error: any) {
        this.authError = error;
        throw error.response?.data?.message || "Registrering feilet";
      }
    },

    async login(credentials: { email: string; password: string }): Promise<boolean> {
      try {
        const service = new BaseService("auth"); // ✅ Corrected instantiation
        const response = await service.post("/login", credentials);

        this.token = response.token; // ✅ Fix: response.data is unnecessary, response itself is the data
        localStorage.setItem("token", this.token);
        this.isAuthenticated = true;
        this.user = response.user; // ✅ Fix: Correctly assigning user
        return true;
      } catch (error: any) {
        throw error.response?.data?.message || "Innlogging feilet";
      }
    },

    logout() {
      this.token = '';
      this.user = null;
      this.isAuthenticated = false;
      localStorage.removeItem("token");
    },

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
        console.error("checkAuth failed:", error);
      }
    },
  },
});
