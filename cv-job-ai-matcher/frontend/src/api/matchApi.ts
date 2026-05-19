import { http } from "./http";
import type { CreateMatchRequest, MatchReportResponse } from "../types/api";

export async function createMatch(
  payload: CreateMatchRequest,
): Promise<MatchReportResponse> {
  const { data } = await http.post<MatchReportResponse>("/api/matches", payload);
  return data;
}

export async function getMatch(id: number): Promise<MatchReportResponse> {
  const { data } = await http.get<MatchReportResponse>(`/api/matches/${id}`);
  return data;
}

export async function getUserMatches(userId: number): Promise<MatchReportResponse[]> {
  const { data } = await http.get<MatchReportResponse[]>(`/api/matches/user/${userId}`);
  return data;
}