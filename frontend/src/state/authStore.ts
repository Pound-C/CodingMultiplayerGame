import { create } from "zustand";
import { api, ApiError, clearAuth, getStoredAuth, storeAuth } from "../api/client";
import type { AuthResponse } from "../api/types";
import { resetStompConnection } from "../ws/connection";

interface AuthState {
  token: string | null;
  userId: number | null;
  username: string | null;
  rating: number | null;
  loading: boolean;
  error: string | null;
  login: (username: string, password: string) => Promise<void>;
  register: (username: string, email: string, password: string) => Promise<void>;
  logout: () => void;
  updateRating: (rating: number) => void;
}

const stored = getStoredAuth();

function applyAuth(
  set: (partial: Partial<AuthState>) => void,
  res: AuthResponse,
) {
  storeAuth(res);
  set({
    token: res.token,
    userId: res.userId,
    username: res.username,
    rating: res.rating,
    loading: false,
    error: null,
  });
}

export const useAuthStore = create<AuthState>((set, get) => ({
  token: stored?.token ?? null,
  userId: stored?.userId ?? null,
  username: stored?.username ?? null,
  rating: stored?.rating ?? null,
  loading: false,
  error: null,

  login: async (username, password) => {
    set({ loading: true, error: null });
    try {
      const res = await api.post<AuthResponse>("/api/auth/login", { username, password });
      applyAuth(set, res);
    } catch (e) {
      set({ loading: false, error: e instanceof ApiError ? e.message : "Login failed" });
      throw e;
    }
  },

  register: async (username, email, password) => {
    set({ loading: true, error: null });
    try {
      const res = await api.post<AuthResponse>("/api/auth/register", { username, email, password });
      applyAuth(set, res);
    } catch (e) {
      set({ loading: false, error: e instanceof ApiError ? e.message : "Registration failed" });
      throw e;
    }
  },

  logout: () => {
    clearAuth();
    resetStompConnection();
    set({ token: null, userId: null, username: null, rating: null });
  },

  // Keeps the displayed rating in sync after a match changes it server-side (login/register
  // responses are the only other place `rating` gets set, and those only happen once per session).
  updateRating: (rating) => {
    const { token, userId, username } = get();
    if (token == null || userId == null || username == null) return;
    storeAuth({ token, userId, username, rating });
    set({ rating });
  },
}));
