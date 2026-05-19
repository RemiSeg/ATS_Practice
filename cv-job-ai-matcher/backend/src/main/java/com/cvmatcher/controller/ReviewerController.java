package com.cvmatcher.controller;

import com.cvmatcher.dto.request.ReviewerFeedbackRequest;
import com.cvmatcher.dto.response.MatchReportResponse;
import com.cvmatcher.dto.response.ReviewerFeedbackResponse;
import com.cvmatcher.service.ReviewerService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviewer")
public class ReviewerController {
    private final ReviewerService service;
    public ReviewerController(ReviewerService service) { this.service = service; }
    @GetMapping("/{reviewerId}/reports") public List<MatchReportResponse> reports(@PathVariable Long reviewerId){ return service.getAllReportsForReviewer(reviewerId); }
    @GetMapping("/{reviewerId}/reports/{reportId}") public MatchReportResponse report(@PathVariable Long reviewerId,@PathVariable Long reportId){ return service.getReportForReviewer(reviewerId, reportId); }
    @PostMapping("/reports/{reportId}/feedback") public ReviewerFeedbackResponse feedback(@PathVariable Long reportId,@Valid @RequestBody ReviewerFeedbackRequest request){ return service.submitFeedback(reportId, request); }
}
