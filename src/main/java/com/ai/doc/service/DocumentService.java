
package com.ai.doc.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.ai.doc.entity.DocumentChunk;

import com.ai.doc.repository.DocumentChunkRepository;
import com.ai.doc.repository.DocumentRepository;

@Service
public class DocumentService {

	private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

	private final DocumentRepository repository;
	private final SpringAiPdfReaderService springAiPdfReaderService;
	private final TextChunkingService textChunkingService;
	private final DocumentChunkRepository chunkRepository;

	public DocumentService(SpringAiPdfReaderService springAiPdfReaderService, DocumentRepository repository,
			TextChunkingService textChunkingService, DocumentChunkRepository chunkRepository) {
		this.repository = repository;
		this.springAiPdfReaderService = springAiPdfReaderService;
		this.textChunkingService = textChunkingService;
		this.chunkRepository = chunkRepository;
	}

	@Value("${app.storage.location}")
	private String storageLocation;

	public com.ai.doc.entity.Document upload(MultipartFile file) throws IOException {

		if (file.isEmpty()) {
			log.warn("PDF upload rejected: file is empty");
			throw new IllegalArgumentException("File cannot be empty");
		}

		if (!"application/pdf".equals(file.getContentType())) {
			log.warn("PDF upload rejected: unsupported content type");
			throw new IllegalArgumentException("Only PDF files are allowed");
		}

		log.info("PDF upload started. Original filename: {}, Size: {} bytes", file.getOriginalFilename(),
				file.getSize());

		try {
			Path directory = Paths.get(storageLocation).toAbsolutePath().normalize();

			Files.createDirectories(directory);

			String storedName = UUID.randomUUID() + ".pdf";
			Path target = directory.resolve(storedName);

			Files.copy(file.getInputStream(), target);

			com.ai.doc.entity.Document document = new com.ai.doc.entity.Document();

			document.setFileName(StringUtils.cleanPath(file.getOriginalFilename()));

			document.setFileType("application/pdf");
			document.setFilePath(target.toString());
			document.setFileSize(file.getSize());
			document.setUploadedAt(LocalDateTime.now());
			log.info("PDF saved successfully at: {}", target);
			com.ai.doc.entity.Document savedDocument = repository.save(document);

			// Read PDF using Spring AI
			List<Document> pages = springAiPdfReaderService.readPdf(document.getFilePath());

			// Combine text from all pages
			String extractedText = pages.stream().map(Document::getText).collect(Collectors.joining("\n\n"));

			log.info("Spring AI PDF reading completed. Pages: {}, Characters: {}", pages.size(),
					extractedText.length());

			// Split extracted text using existing custom chunking
			List<String> chunks = textChunkingService.splitText(extractedText);

			log.info("Text chunking completed. Total chunks: {}", chunks.size());

			// Save document first to generate its ID
			

			log.info("Document metadata saved. Document ID: {}", savedDocument.getId());

			// Prepare chunk entities
			List<DocumentChunk> chunkEntities = new ArrayList<>();

			for (int i = 0; i < chunks.size(); i++) {

				DocumentChunk chunk = new DocumentChunk();

				chunk.setDocument(savedDocument);
				chunk.setChunkText(chunks.get(i));
				chunk.setChunkIndex(i);

				chunkEntities.add(chunk);
			}

			// Save all chunks in MySQL
			chunkRepository.saveAll(chunkEntities);

			log.info("Saved {} chunks for document ID: {}", chunkEntities.size(), savedDocument.getId());

			log.info("PDF upload and processing completed successfully. Document ID: {}", savedDocument.getId());

			return savedDocument;

		} catch (IOException | RuntimeException e) {
			log.error("PDF upload or processing failed", e);
			throw e;
		}
	}
}
