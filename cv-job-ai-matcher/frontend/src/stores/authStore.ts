import { defineStore } from "pinia";
import { loginUser, registerUser } from "../api/authApi";
import type { AuthResponse, LoginRequest, RegisterRequest, UserRole } from "../types/api";

const AUTH_STORAGE_KEY = "ats_auth";

interface AuthState {
  userId: number | null;
  username: string | null;
  role: UserRole | null;
}

function loadStoredAuth(): AuthState {
  const raw = localStorage.getItem(AUTH_STORAGE_KEY);

  if (!raw) {
    return {
      userId: null,
      username: null,
      role: null,
    };
  }

  try {
    return JSON.parse(raw) as AuthState;
  } catch {
    localStorage.removeItem(AUTH_STORAGE_KEY);
    return {
      userId: null,
      username: null,
      role: null,
    };
  }
}

export const useAuthStore = defineStore("auth", {
  state: (): AuthState => loadStoredAuth(),

  getters: {
    isAuthenticated: (state) => Boolean(state.userId && state.username && state.role),
    isCandidate: (state) => state.role === "USER",
    isReviewer: (state) => state.role === "REVIEWER",
  },

  actions: {
    persist(response: AuthResponse) {
      this.userId = response.userId;
      this.username = response.username;
      this.role = response.role;

      localStorage.setItem(
        AUTH_STORAGE_KEY,
        JSON.stringify({
          userId: this.userId,
          username: this.username,
          role: this.role,
        }),
      );
    },

    async login(payload: LoginRequest) {
      const response = await loginUser(payload);
      this.persist(response);
      return response;
    },

    async register(payload: RegisterRequest) {
      const response = await registerUser(payload);
      this.persist(response);
      return response;
    },

    logout() {
      this.userId = null;
      this.username = null;
      this.role = null;
      localStorage.removeItem(AUTH_STORAGE_KEY);
    },
  },
});