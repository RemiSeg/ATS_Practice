package com.cvmatcher.controller;

import com.cvmatcher.dto.response.CvDocumentResponse;
import com.cvmatcher.service.CvService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/cvs")
public class CvController {
    private final CvService cvService;
    public CvController(CvService cvService) { this.cvService = cvService; }
    @PostMapping("/upload")
    public CvDocumentResponse uploadCv(@RequestParam Long userId, @RequestParam MultipartFile file) { return cvService.uploadCv(userId, file); }
    @GetMapping("/user/{userId}")
    public List<CvDocumentResponse> getByUser(@PathVariable Long userId) { return cvService.getCvsByUser(userId); }
    @GetMapping("/{id}")
    public CvDocumentResponse getById(@PathVariable Long id) { return cvService.getCv(id); }
}
