import { http } from "./http";
import type {
  MatchReportResponse,
  ReviewerFeedbackRequest,
  ReviewerFeedbackResponse,
} from "../types/api";

export async function getReviewerReports(
  reviewerId: number,
): Promise<MatchReportResponse[]> {
  const { data } = await http.get<MatchReportResponse[]>(
    `/api/reviewer/${reviewerId}/reports`,
  );
  return data;
}

export async function getReviewerReport(
  reviewerId: number,
  reportId: number,
): Promise<MatchReportResponse> {
  const { data } = await http.get<MatchReportResponse>(
    `/api/reviewer/${reviewerId}/reports/${reportId}`,
  );
  return data;
}

export async function submitReviewerFeedback(
  reportId: number,
  payload: ReviewerFeedbackRequest,
): Promise<ReviewerFeedbackResponse> {
  const { data } = await http.post<ReviewerFeedbackResponse>(
    `/api/reviewer/reports/${reportId}/feedback`,
    payload,
  );
  return data;
}