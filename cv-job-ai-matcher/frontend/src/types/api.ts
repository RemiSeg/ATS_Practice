export type UserRole = "USER" | "REVIEWER";

export type MatchStatus =
  | "PENDING"
  | "PROCESSING"
  | "COMPLETED"
  | "FAILED"
  | "REVIEWED"
  | "APPROVED"
  | "REJECTED";

export type ReviewerDecision = "APPROVED" | "REJECTED" | "NEEDS_REVIEW";

export interface AuthResponse {
  userId: number;
  username: string;
  role: UserRole;
  message: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  role: UserRole;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface CvDocumentResponse {
  id: number;
  userId: number;
  fileName: string;
  extractedTextPreview?: string;
  extractedText?: string;
  createdAt: string;
}

export interface JobDescriptionResponse {
  id: number;
  createdByUserId: number;
  title: string;
  company: string;
  descriptionText: string;
  createdAt: string;
}

export interface CreateJobRequest {
  userId: number;
  title: string;
  company: string;
  descriptionText: string;
}

export interface CreateMatchRequest {
  userId: number;
  cvDocumentId: number;
  jobDescriptionId: number;
}

export interface MatchReportResponse {
  id: number;
  userId: number;
  cvDocumentId: number;
  jobDescriptionId: number;
  overallScore?: number | null;
  matchedSkills?: string[] | string | null;
  missingSkills?: string[] | string | null;
  strengths?: string[] | string | null;
  weaknesses?: string[] | string | null;
  experienceMatch?: string | null;
  educationMatch?: string | null;
  recommendation?: string | null;
  aiExplanation?: string | null;
  status: MatchStatus;
  createdAt: string;
}

export interface ReviewerFeedbackRequest {
  reviewerId: number;
  reviewerScore: number;
  reviewerNotes: string;
  decision: ReviewerDecision;
}

export interface ReviewerFeedbackResponse {
  id: number;
  reportId: number;
  reviewerId: number;
  reviewerScore: number;
  reviewerNotes: string;
  decision: ReviewerDecision;
  createdAt: string;
}

export interface BackendError {
  timestamp?: string;
  message?: string;
  error?: string;
  status?: number;
}