import { http } from "./http";
import type { AuthResponse, LoginRequest, RegisterRequest } from "../types/api";

export async function registerUser(payload: RegisterRequest): Promise<AuthResponse> {
  const { data } = await http.post<AuthResponse>("/api/auth/register", payload);
  return data;
}

export async function loginUser(payload: LoginRequest): Promise<AuthResponse> {
  const { data } = await http.post<AuthResponse>("/api/auth/login", payload);
  return data;
}