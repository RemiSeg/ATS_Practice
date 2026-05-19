package com.cvmatcher.service;

import com.cvmatcher.dto.request.ReviewerFeedbackRequest;
import com.cvmatcher.dto.response.MatchReportResponse;
import com.cvmatcher.dto.response.ReviewerFeedbackResponse;
import com.cvmatcher.enums.MatchStatus;
import com.cvmatcher.enums.ReviewerDecision;
import com.cvmatcher.enums.UserRole;
import com.cvmatcher.exception.BadRequestException;
import com.cvmatcher.exception.NotFoundException;
import com.cvmatcher.exception.UnauthorizedException;
import com.cvmatcher.model.MatchReport;
import com.cvmatcher.model.ReviewerFeedback;
import com.cvmatcher.model.User;
import com.cvmatcher.repository.MatchReportRepository;
import com.cvmatcher.repository.ReviewerFeedbackRepository;
import com.cvmatcher.repository.UserRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ReviewerService {

    private static final Logger log = LoggerFactory.getLogger(ReviewerService.class);

    private final UserRepository userRepository;
    private final MatchReportRepository matchReportRepository;
    private final ReviewerFeedbackRepository reviewerFeedbackRepository;
    private final MatchReportService matchReportService;

    public ReviewerService(
            UserRepository userRepository,
            MatchReportRepository matchReportRepository,
            ReviewerFeedbackRepository reviewerFeedbackRepository,
            MatchReportService matchReportService
    ) {
        this.userRepository = userRepository;
        this.matchReportRepository = matchReportRepository;
        this.reviewerFeedbackRepository = reviewerFeedbackRepository;
        this.matchReportService = matchReportService;
    }

    public List<MatchReportResponse> getAllReportsForReviewer(Long reviewerId) {
        validateReviewer(reviewerId);

        return matchReportRepository.findAll()
                .stream()
                .map(matchReportService::toResponse)
                .toList();
    }

    public MatchReportResponse getReportForReviewer(Long reviewerId, Long reportId) {
        validateReviewer(reviewerId);

        return matchReportService.toResponse(matchReportService.getReportEntity(reportId));
    }

    public ReviewerFeedbackResponse submitFeedback(Long reportId, ReviewerFeedbackRequest request) {
        User reviewer = validateReviewer(request.reviewerId());
        MatchReport report = matchReportService.getReportEntity(reportId);

        if (request.decision() == null) {
            throw new BadRequestException("Reviewer decision is required");
        }

        if (request.reviewerScore() != null
                && (request.reviewerScore() < 0 || request.reviewerScore() > 100)) {
            throw new BadRequestException("Reviewer score must be between 0 and 100");
        }

        ReviewerFeedback feedback = new ReviewerFeedback();
        feedback.setMatchReport(report);
        feedback.setReviewer(reviewer);
        feedback.setReviewerScore(request.reviewerScore());
        feedback.setReviewerNotes(request.reviewerNotes());
        feedback.setDecision(request.decision());

        ReviewerFeedback saved = reviewerFeedbackRepository.save(feedback);

        report.setStatus(mapDecision(request.decision()));
        matchReportRepository.save(report);

        log.info("Reviewer feedback submitted. reportId={}, reviewerId={}", reportId, reviewer.getId());

        return new ReviewerFeedbackResponse(
                saved.getId(),
                reportId,
                reviewer.getId(),
                saved.getReviewerScore(),
                saved.getReviewerNotes(),
                saved.getDecision(),
                saved.getCreatedAt()
        );
    }

    private User validateReviewer(Long reviewerId) {
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new NotFoundException("Reviewer not found"));

        if (reviewer.getRole() != UserRole.REVIEWER) {
            throw new UnauthorizedException("User is not a reviewer");
        }

        return reviewer;
    }

    private MatchStatus mapDecision(ReviewerDecision decision) {
        return switch (decision) {
            case APPROVED -> MatchStatus.APPROVED;
            case REJECTED -> MatchStatus.REJECTED;
            case NEEDS_REVIEW -> MatchStatus.REVIEWED;
        };
    }
}