//
//package com.ai.doc.service;
//
//import java.io.IOException;
//import java.nio.file.Path;
//
//import org.apache.pdfbox.Loader;
//import org.apache.pdfbox.pdmodel.PDDocument;
//import org.apache.pdfbox.text.PDFTextStripper;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Service;
//
//@Service
//public class PdfExtractionService {
//
//    private static final Logger log =
//            LoggerFactory.getLogger(PdfExtractionService.class);
//
//    public String extractText(String filePath) throws IOException {
//
//        log.info("Starting PDF text extraction");
//
//        try (PDDocument document =
//                Loader.loadPDF(Path.of(filePath).toFile())) {
//
//            PDFTextStripper stripper = new PDFTextStripper();
//
//            String extractedText = stripper.getText(document);
//
//            log.info(
//                    "PDF extraction completed. Pages: {}, Characters: {}",
//                    document.getNumberOfPages(),
//                    extractedText.length());
//
//            return extractedText;
//
//        } catch (IOException e) {
//            log.error("Failed to extract text from PDF", e);
//            throw e;
//        }
//    }
//}
