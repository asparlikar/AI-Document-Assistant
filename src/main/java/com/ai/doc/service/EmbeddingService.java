package com.ai.doc.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import com.ai.doc.entity.ChunkEmbedding;
import com.ai.doc.entity.DocumentChunk;
import com.ai.doc.repository.ChunkEmbeddingRepository;
import com.ai.doc.repository.DocumentChunkRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class EmbeddingService {

	private static final Logger log = LoggerFactory.getLogger(EmbeddingService.class);

	private final DocumentChunkRepository chunkRepository;
	private final ChunkEmbeddingRepository embeddingRepository;
	private final ObjectMapper objectMapper;
	private final EmbeddingModel embeddingModel;

	public EmbeddingService(DocumentChunkRepository chunkRepository, ChunkEmbeddingRepository embeddingRepository,
			ObjectMapper objectMapper, EmbeddingModel embeddingModel) {

		this.chunkRepository = chunkRepository;
		this.embeddingRepository = embeddingRepository;
		this.objectMapper = objectMapper;
		this.embeddingModel = embeddingModel;

		log.info("EmbeddingService initialized successfully");
	}

	// Generate embeddings using Spring AI
	public List<Double> generateEmbedding(String text) {

		log.debug("Generating embedding using Spring AI");

		float[] vector = embeddingModel.embed(text);

		List<Double> embedding = new ArrayList<>(vector.length);

		for (float value : vector) {
			embedding.add((double) value);
		}

		log.debug("Embedding generated. Dimensions: {}", embedding.size());

		return embedding;
	}

	// Generate and save embeddings for document chunks
	public void embedDocumentChunks(Long documentId) throws Exception {

		log.info("Embedding generation started for document ID: {}", documentId);

		try {

			List<DocumentChunk> chunks = chunkRepository.findByDocument_IdOrderByChunkIndexAsc(documentId);

			log.info("Found {} chunks for document ID: {}", chunks.size(), documentId);

			int savedCount = 0;
			int skippedCount = 0;

			for (DocumentChunk chunk : chunks) {

				Optional<ChunkEmbedding> existing = embeddingRepository.findByChunkId(chunk.getId());

				if (existing.isPresent()) {
					skippedCount++;
					continue;
				}

				// Generate embedding using Spring AI
				List<Double> embedding = generateEmbedding(chunk.getChunkText());

				// Convert embedding to JSON
				String embeddingJson = objectMapper.writeValueAsString(embedding);

				ChunkEmbedding entity = new ChunkEmbedding();

				entity.setChunkId(chunk.getId());
				entity.setDocumentId(documentId);
				entity.setEmbedding(embeddingJson);

				embeddingRepository.save(entity);

				savedCount++;

				log.debug("Embedding saved for chunk ID: {}", chunk.getId());
			}

			log.info("Embedding generation completed for document ID: {}. Saved: {}, Skipped: {}", documentId,
					savedCount, skippedCount);

		} catch (Exception e) {

			log.error("Embedding generation failed for document ID: {}", documentId, e);

			throw e;
		}
	}
	
}