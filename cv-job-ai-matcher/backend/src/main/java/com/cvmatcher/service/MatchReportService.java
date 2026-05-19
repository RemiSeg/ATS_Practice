package com.cvmatcher.service;

import com.cvmatcher.dto.request.CreateMatchReportRequest;
import com.cvmatcher.dto.response.MatchReportResponse;
import com.cvmatcher.enums.MatchStatus;
import com.cvmatcher.exception.NotFoundException;
import com.cvmatcher.exception.UnauthorizedException;
import com.cvmatcher.model.CvDocument;
import com.cvmatcher.model.JobDescription;
import com.cvmatcher.model.MatchReport;
import com.cvmatcher.model.User;
import com.cvmatcher.repository.CvDocumentRepository;
import com.cvmatcher.repository.JobDescriptionRepository;
import com.cvmatcher.repository.MatchReportRepository;
import com.cvmatcher.repository.UserRepository;
import com.cvmatcher.util.JsonUtils;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class MatchReportService {

    private static final Logger log = LoggerFactory.getLogger(MatchReportService.class);

    private final UserRepository userRepository;
    private final CvDocumentRepository cvDocumentRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final MatchReportRepository matchReportRepository;
    private final MatchProcessingService matchProcessingService;

    public MatchReportService(
            UserRepository userRepository,
            CvDocumentRepository cvDocumentRepository,
            JobDescriptionRepository jobDescriptionRepository,
            MatchReportRepository matchReportRepository,
            MatchProcessingService matchProcessingService
    ) {
        this.userRepository = userRepository;
        this.cvDocumentRepository = cvDocumentRepository;
        this.jobDescriptionRepository = jobDescriptionRepository;
        this.matchReportRepository = matchReportRepository;
        this.matchProcessingService = matchProcessingService;
    }

    @Transactional
    public MatchReportResponse createMatch(CreateMatchReportRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        CvDocument cv = cvDocumentRepository.findById(request.cvDocumentId())
                .orElseThrow(() -> new NotFoundException("CV not found"));

        JobDescription job = jobDescriptionRepository.findById(request.jobDescriptionId())
                .orElseThrow(() -> new NotFoundException("Job not found"));

        if (!cv.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("CV does not belong to user");
        }

        MatchReport report = new MatchReport();
        report.setUser(user);
        report.setCvDocument(cv);
        report.setJobDescription(job);
        report.setStatus(MatchStatus.PENDING);

        MatchReport saved = matchReportRepository.save(report);

        log.info("Match report created. reportId={}, userId={}, cvId={}, jobId={}",
                saved.getId(),
                user.getId(),
                cv.getId(),
                job.getId()
        );

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                matchProcessingService.processMatchAsync(saved.getId());
            }
        });

        return toResponse(saved);
    }

    public List<MatchReportResponse> getAllReports() {
        return matchReportRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<MatchReportResponse> getReportsByUser(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return matchReportRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public MatchReportResponse getReport(Long id) {
        return toResponse(getReportEntity(id));
    }

    public MatchReport getReportEntity(Long id) {
        return matchReportRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Match report not found"));
    }

    public MatchReportResponse toResponse(MatchReport report) {
        return new MatchReportResponse(
                report.getId(),
                report.getUser().getId(),
                report.getCvDocument().getId(),
                report.getJobDescription().getId(),
                report.getOverallScore(),
                JsonUtils.fromJsonList(report.getMatchedSkills()),
                JsonUtils.fromJsonList(report.getMissingSkills()),
                JsonUtils.fromJsonList(report.getStrengths()),
                JsonUtils.fromJsonList(report.getWeaknesses()),
                report.getExperienceMatch(),
                report.getEducationMatch(),
                report.getRecommendation(),
                report.getAiExplanation(),
                report.getStatus(),
                report.getCreatedAt()
        );
    }
}