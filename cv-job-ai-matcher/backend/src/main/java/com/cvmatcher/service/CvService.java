package com.cvmatcher.service;

import com.cvmatcher.dto.response.CvDocumentResponse;
import com.cvmatcher.exception.BadRequestException;
import com.cvmatcher.exception.NotFoundException;
import com.cvmatcher.model.CvDocument;
import com.cvmatcher.model.User;
import com.cvmatcher.repository.CvDocumentRepository;
import com.cvmatcher.repository.UserRepository;
import com.cvmatcher.util.TextCleaner;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CvService {
    private static final Logger log = LoggerFactory.getLogger(CvService.class);
    private final UserRepository userRepository;
    private final CvDocumentRepository cvDocumentRepository;
    private final PdfExtractionService pdfExtractionService;

    public CvService(UserRepository userRepository, CvDocumentRepository cvDocumentRepository,
                     PdfExtractionService pdfExtractionService) {
        this.userRepository = userRepository;
        this.cvDocumentRepository = cvDocumentRepository;
        this.pdfExtractionService = pdfExtractionService;
    }

    public CvDocumentResponse uploadCv(Long userId, MultipartFile file) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        if (file == null || file.isEmpty()) throw new BadRequestException("File is required");
        String fileName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!(fileName.endsWith(".pdf") || "application/pdf".equalsIgnoreCase(file.getContentType()))) {
            throw new BadRequestException("Only PDF files are allowed");
        }
        log.info("CV upload started. userId={}", userId);
        String extracted = pdfExtractionService.extractText(file);
        CvDocument cv = new CvDocument();
        cv.setUser(user);
        cv.setFileName(file.getOriginalFilename());
        cv.setExtractedText(extracted);
        CvDocument saved = cvDocumentRepository.save(cv);
        log.info("CV upload completed. userId={}, cvId={}", userId, saved.getId());
        return toResponse(saved);
    }

    public List<CvDocumentResponse> getCvsByUser(Long userId) {
        userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        return cvDocumentRepository.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    public CvDocumentResponse getCv(Long id) {
        return toResponse(getCvEntity(id));
    }

    public CvDocument getCvEntity(Long id) {
        return cvDocumentRepository.findById(id).orElseThrow(() -> new NotFoundException("CV document not found"));
    }

    private CvDocumentResponse toResponse(CvDocument cv) {
        return new CvDocumentResponse(cv.getId(), cv.getUser().getId(), cv.getFileName(),
                TextCleaner.preview(cv.getExtractedText(), 500), cv.getCreatedAt());
    }
}
