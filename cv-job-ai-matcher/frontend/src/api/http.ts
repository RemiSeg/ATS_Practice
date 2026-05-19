import axios, { AxiosError } from "axios";
import type { BackendError } from "../types/api";

export const API_BASE_URL = "";

export const http = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000,
});

export function getApiErrorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const axiosError = error as AxiosError<BackendError>;

    return (
      axiosError.response?.data?.message ||
      axiosError.response?.data?.error ||
      axiosError.message ||
      "Unexpected backend error."
    );
  }

  if (error instanceof Error) {
    return error.message;
  }

  return "Unexpected error.";
}