import { http } from "./http";
import type { CreateJobRequest, JobDescriptionResponse } from "../types/api";

export async function getJobs(): Promise<JobDescriptionResponse[]> {
  const { data } = await http.get<JobDescriptionResponse[]>("/api/jobs");
  return data;
}

export async function getJob(id: number): Promise<JobDescriptionResponse> {
  const { data } = await http.get<JobDescriptionResponse>(`/api/jobs/${id}`);
  return data;
}

export async function createJob(
  payload: CreateJobRequest,
): Promise<JobDescriptionResponse> {
  const { data } = await http.post<JobDescriptionResponse>("/api/jobs", payload);
  return data;
}