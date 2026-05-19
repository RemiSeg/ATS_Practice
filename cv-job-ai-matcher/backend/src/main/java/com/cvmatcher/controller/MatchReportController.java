package com.cvmatcher.controller;

import com.cvmatcher.dto.request.CreateMatchReportRequest;
import com.cvmatcher.dto.response.MatchReportResponse;
import com.cvmatcher.service.MatchReportService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
public class MatchReportController {
    private final MatchReportService service;
    public MatchReportController(MatchReportService service) { this.service = service; }
    @PostMapping public MatchReportResponse create(@Valid @RequestBody CreateMatchReportRequest r){ return service.createMatch(r); }
    @GetMapping public List<MatchReportResponse> all(){ return service.getAllReports(); }
    @GetMapping("/{id}") public MatchReportResponse byId(@PathVariable Long id){ return service.getReport(id); }
    @GetMapping("/user/{userId}") public List<MatchReportResponse> byUser(@PathVariable Long userId){ return service.getReportsByUser(userId); }
}
