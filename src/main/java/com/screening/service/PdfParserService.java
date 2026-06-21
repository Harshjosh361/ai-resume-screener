package com.screening.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * Service for extracting plain text from uploaded PDF resume files.
 * Uses Apache PDFBox to parse PDF content.
 */
@Service
@Slf4j
public class PdfParserService {

    /**
     * Extracts all text content from a PDF file.
     *
     * @param file The uploaded PDF MultipartFile
     * @return Extracted text as a String
     * @throws IOException if the file cannot be parsed
     */
    public String extractText(MultipartFile file) throws IOException {
        log.info("Parsing PDF file: {} (size: {} bytes)", file.getOriginalFilename(), file.getSize());

        try (InputStream inputStream = file.getInputStream();
             PDDocument document = PDDocument.load(inputStream)) {

            if (document.isEncrypted()) {
                throw new IOException("Cannot process encrypted PDF. Please remove password protection.");
            }

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);

            log.info("Successfully extracted {} characters from PDF", text.length());
            return text.trim();
        }
    }
}
