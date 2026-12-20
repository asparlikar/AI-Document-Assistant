
package com.ai.doc.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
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
import com.ai.doc.exception.DuplicateDocumentException;
import com.ai.doc.repository.DocumentChunkRepository;
import com.ai.doc.repository.DocumentRepository;

@Service
public class DocumentService {

	private static final Logger log = LoggerFactory.getLogger(DocumentService.class);

	private final DocumentRepository repository;
	private final SpringAiPdfReaderService springAiPdfReaderService;
	private final TextChunkingService textChunkingService;
	private final DocumentChunkRepository chunkRepository;
	private final EmbeddingService embeddingService;

	public DocumentService(SpringAiPdfReaderService springAiPdfReaderService, DocumentRepository repository,
			TextChunkingService textChunkingService, DocumentChunkRepository chunkRepository,
			EmbeddingService embeddingService) {

		this.repository = repository;
		this.springAiPdfReaderService = springAiPdfReaderService;
		this.textChunkingService = textChunkingService;
		this.chunkRepository = chunkRepository;
		this.embeddingService = embeddingService;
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

		Path target = null;

		try {
			// 1. Create storage directory
			Path directory = Paths.get(storageLocation).toAbsolutePath().normalize();

			Files.createDirectories(directory);

			// 2. Save uploaded PDF temporarily
			String storedName = UUID.randomUUID() + ".pdf";
			target = directory.resolve(storedName);

			Files.copy(file.getInputStream(), target);

			log.info("PDF saved temporarily at: {}", target);

			// 3. Extract PDF text
			List<Document> pages = springAiPdfReaderService.readPdf(target.toString());

			// 4. Combine text from all pages
			String extractedText = pages.stream().map(Document::getText).collect(Collectors.joining("\n\n"));

			log.info("PDF reading completed. Pages: {}, Characters: {}", pages.size(), extractedText.length());

			if (extractedText.isBlank()) {
				throw new IllegalArgumentException("PDF contains no extractable text");
			}

			// 5. Generate content hash
			String contentHash = calculateContentHash(extractedText);

			// 6. Check duplicate content
			if (repository.existsByContentHash(contentHash)) {

				log.warn("Duplicate PDF rejected: {}", file.getOriginalFilename());

				throw new DuplicateDocumentException("A PDF with identical content has already been uploaded.");
			}

			// 7. Create and save document metadata
			com.ai.doc.entity.Document document = new com.ai.doc.entity.Document();

			document.setFileName(StringUtils.cleanPath(file.getOriginalFilename()));

			document.setFileType("application/pdf");
			document.setFilePath(target.toString());
			document.setFileSize(file.getSize());
			document.setUploadedAt(LocalDateTime.now());
			document.setContentHash(contentHash);

			com.ai.doc.entity.Document savedDocument = repository.save(document);

			log.info("Document metadata saved. Document ID: {}", savedDocument.getId());

			// 8. Split extracted text into chunks
			List<String> chunks = textChunkingService.splitText(extractedText);

			log.info("Text chunking completed. Total chunks: {}", chunks.size());

			// 9. Prepare chunk entities
			List<DocumentChunk> chunkEntities = new ArrayList<>();

			for (int i = 0; i < chunks.size(); i++) {

				DocumentChunk chunk = new DocumentChunk();

				chunk.setDocument(savedDocument);
				chunk.setChunkText(chunks.get(i));
				chunk.setChunkIndex(i);

				chunkEntities.add(chunk);
			}

			// 10. Save chunks in MySQL
			chunkRepository.saveAll(chunkEntities);

			log.info("Saved {} chunks for document ID: {}", chunkEntities.size(), savedDocument.getId());

			// 11. Generate and save embeddings automatically
			try {
				embeddingService.embedDocumentChunks(savedDocument.getId());
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();

			}

			log.info("PDF upload and processing completed successfully. Document ID: {}", savedDocument.getId());

			return savedDocument;

		} catch (IOException | RuntimeException e) {

			// Clean up temporary PDF if processing fails
			if (target != null) {
				try {
					Files.deleteIfExists(target);
				} catch (IOException cleanupException) {
					log.error("Failed to delete temporary PDF: {}", target, cleanupException);
				}
			}

			log.error("PDF upload or processing failed", e);
			throw e;
		}
	}

	// Normalize extracted text before hashing
	private String normalizeText(String text) {

		return Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
	}

	// Generate SHA-256 hash of normalized text
	private String calculateContentHash(String text) {

		try {

			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			String normalizedText = normalizeText(text);

			byte[] hash = digest.digest(normalizedText.getBytes(StandardCharsets.UTF_8));

			return HexFormat.of().formatHex(hash);

		} catch (NoSuchAlgorithmException e) {

			log.error("SHA-256 algorithm not available", e);

			throw new IllegalStateException("Unable to generate document content hash", e);
		}
	}
}
