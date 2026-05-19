package com.cvmatcher.service;

import com.cvmatcher.dto.request.CreateJobDescriptionRequest;
import com.cvmatcher.dto.response.JobDescriptionResponse;
import com.cvmatcher.exception.BadRequestException;
import com.cvmatcher.exception.NotFoundException;
import com.cvmatcher.model.JobDescription;
import com.cvmatcher.model.User;
import com.cvmatcher.repository.JobDescriptionRepository;
import com.cvmatcher.repository.UserRepository;
import com.cvmatcher.util.TextCleaner;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class JobDescriptionService {
    private static final Logger log = LoggerFactory.getLogger(JobDescriptionService.class);
    private final UserRepository userRepository;
    private final JobDescriptionRepository jobDescriptionRepository;

    public JobDescriptionService(UserRepository userRepository, JobDescriptionRepository jobDescriptionRepository) {
        this.userRepository = userRepository;
        this.jobDescriptionRepository = jobDescriptionRepository;
    }

    public JobDescriptionResponse createJob(CreateJobDescriptionRequest request) {
        User user = userRepository.findById(request.userId()).orElseThrow(() -> new NotFoundException("User not found"));
        if (TextCleaner.isBlank(request.title()) || TextCleaner.isBlank(request.company()) || TextCleaner.isBlank(request.descriptionText())) {
            throw new BadRequestException("Title, company, and description are required");
        }
        JobDescription job = new JobDescription();
        job.setCreatedBy(user);
        job.setTitle(TextCleaner.clean(request.title()));
        job.setCompany(TextCleaner.clean(request.company()));
        job.setDescriptionText(TextCleaner.clean(request.descriptionText()));
        JobDescription saved = jobDescriptionRepository.save(job);
        log.info("Job created. jobId={}, userId={}", saved.getId(), user.getId());
        return toResponse(saved);
    }

    public List<JobDescriptionResponse> getAllJobs() { return jobDescriptionRepository.findAll().stream().map(this::toResponse).toList(); }
    
    public List<JobDescriptionResponse> getJobsByUser(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return jobDescriptionRepository.findByCreatedById(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public JobDescriptionResponse getJob(Long id) { return toResponse(getJobEntity(id)); }
    public JobDescription getJobEntity(Long id) { return jobDescriptionRepository.findById(id).orElseThrow(() -> new NotFoundException("Job description not found")); }

    private JobDescriptionResponse toResponse(JobDescription j) {
        return new JobDescriptionResponse(j.getId(), j.getCreatedBy().getId(), j.getTitle(), j.getCompany(), j.getDescriptionText(), j.getCreatedAt());
    }
}
