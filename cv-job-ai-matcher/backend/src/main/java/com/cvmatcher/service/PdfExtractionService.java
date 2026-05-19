package com.cvmatcher.service;

import com.cvmatcher.exception.BadRequestException;
import com.cvmatcher.util.TextCleaner;
import java.io.IOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PdfExtractionService {

    public String extractText(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("PDF file is required");
        }
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            String text = new PDFTextStripper().getText(document);
            String cleaned = TextCleaner.clean(text);
            if (TextCleaner.isBlank(cleaned)) {
                throw new BadRequestException("No readable text found in PDF");
            }
            return cleaned;
        } catch (IOException ex) {
            throw new BadRequestException("Unable to read PDF file");
        }
    }
}
