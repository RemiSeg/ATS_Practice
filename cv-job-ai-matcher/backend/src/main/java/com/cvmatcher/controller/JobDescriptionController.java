package com.cvmatcher.controller;

import com.cvmatcher.dto.request.CreateJobDescriptionRequest;
import com.cvmatcher.dto.response.JobDescriptionResponse;
import com.cvmatcher.service.JobDescriptionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
public class JobDescriptionController {
    private final JobDescriptionService service;
    public JobDescriptionController(JobDescriptionService service) { this.service = service; }
    @PostMapping public JobDescriptionResponse create(@Valid @RequestBody CreateJobDescriptionRequest r){ return service.createJob(r); }
    @GetMapping public List<JobDescriptionResponse> all(){ return service.getAllJobs(); }
    @GetMapping("/{id}") public JobDescriptionResponse byId(@PathVariable Long id){ return service.getJob(id); }
    @GetMapping("/user/{userId}") public List<JobDescriptionResponse> byUser(@PathVariable Long userId){ return service.getJobsByUser(userId); }
}
