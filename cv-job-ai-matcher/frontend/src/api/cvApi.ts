import { http } from "./http";
import type { CvDocumentResponse } from "../types/api";

export async function uploadCv(userId: number, file: File): Promise<CvDocumentResponse> {
  const formData = new FormData();
  formData.append("userId", String(userId));
  formData.append("file", file);

  const { data } = await http.post<CvDocumentResponse>("/api/cvs/upload", formData, {
    headers: {
      "Content-Type": "multipart/form-data",
    },
  });

  return data;
}

export async function getUserCvs(userId: number): Promise<CvDocumentResponse[]> {
  const { data } = await http.get<CvDocumentResponse[]>(`/api/cvs/user/${userId}`);
  return data;
}

export async function getCv(id: number): Promise<CvDocumentResponse> {
  const { data } = await http.get<CvDocumentResponse>(`/api/cvs/${id}`);
  return data;
}