package com.cvmatcher.repository;

import com.cvmatcher.model.ReviewerFeedback;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewerFeedbackRepository extends JpaRepository<ReviewerFeedback, Long> {

    Optional<ReviewerFeedback> findByMatchReportId(Long matchReportId);

    List<ReviewerFeedback> findByReviewerId(Long reviewerId);
}
