
package com.ai.doc.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

@Service
public class SpringAiPdfReaderService {

    private static final Logger log =
            LoggerFactory.getLogger(SpringAiPdfReaderService.class);

    public List<Document> readPdf(String filePath) {

        log.info("Starting PDF reading using Spring AI");

        PagePdfDocumentReader reader =
                new PagePdfDocumentReader(
                        new FileSystemResource(filePath));

        List<Document> documents = reader.read();

        log.info("Spring AI PDF reading completed. Documents: {}",
                documents.size());

        for (Document document : documents) {
            log.info("Page metadata: {}", document.getMetadata());
            log.debug("Extracted text: {}", document.getText());
        }

        return documents;
    }
}
