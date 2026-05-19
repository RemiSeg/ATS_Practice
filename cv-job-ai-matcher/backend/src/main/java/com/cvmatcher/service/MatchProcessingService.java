package com.cvmatcher.service;

import com.cvmatcher.dto.response.AiReviewResponse;
import com.cvmatcher.enums.MatchStatus;
import com.cvmatcher.model.MatchReport;
import com.cvmatcher.repository.MatchReportRepository;
import com.cvmatcher.util.JsonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchProcessingService {

    private static final Logger log = LoggerFactory.getLogger(MatchProcessingService.class);

    private final MatchReportRepository matchReportRepository;
    private final AiReviewService aiReviewService;

    public MatchProcessingService(
            MatchReportRepository matchReportRepository,
            AiReviewService aiReviewService
    ) {
        this.matchReportRepository = matchReportRepository;
        this.aiReviewService = aiReviewService;
    }

    @Async
    @Transactional
    public void processMatchAsync(Long matchReportId) {
        log.info("Async AI match processing started. reportId={}", matchReportId);

        try {
            MatchReport report = matchReportRepository.findById(matchReportId)
                    .orElseThrow(() -> new IllegalStateException("Match report not found: " + matchReportId));

            report.setStatus(MatchStatus.PROCESSING);
            matchReportRepository.save(report);

            AiReviewResponse ai = aiReviewService.review(
                    report.getCvDocument().getExtractedText(),
                    report.getJobDescription().getDescriptionText()
            );

            report.setOverallScore(ai.overallScore());
            report.setMatchedSkills(JsonUtils.toJsonList(ai.matchedSkills()));
            report.setMissingSkills(JsonUtils.toJsonList(ai.missingSkills()));
            report.setStrengths(JsonUtils.toJsonList(ai.strengths()));
            report.setWeaknesses(JsonUtils.toJsonList(ai.weaknesses()));
            report.setExperienceMatch(ai.experienceMatch());
            report.setEducationMatch(ai.educationMatch());
            report.setRecommendation(ai.recommendation());
            report.setAiExplanation(ai.aiExplanation());
            report.setStatus(MatchStatus.COMPLETED);

            matchReportRepository.save(report);

            log.info("Async AI match processing completed. reportId={}, score={}",
                    report.getId(),
                    report.getOverallScore()
            );
        } catch (Exception ex) {
            log.error("Async AI match processing failed. reportId={}", matchReportId, ex);

            matchReportRepository.findById(matchReportId).ifPresent(report -> {
                report.setStatus(MatchStatus.FAILED);
                matchReportRepository.save(report);
            });
        }
    }
}