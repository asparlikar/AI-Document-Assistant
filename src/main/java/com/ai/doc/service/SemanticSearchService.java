package com.ai.doc.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import com.ai.doc.dto.SearchResult;
import com.ai.doc.entity.ChunkEmbedding;
import com.ai.doc.entity.DocumentChunk;
import com.ai.doc.repository.ChunkEmbeddingRepository;
import com.ai.doc.repository.DocumentChunkRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class SemanticSearchService {

	private static final Logger log = LoggerFactory.getLogger(SemanticSearchService.class);

	private final ChunkEmbeddingRepository embeddingRepository;
	private final DocumentChunkRepository chunkRepository;
	private final EmbeddingModel embeddingModel;
	private final SimilarityService similarityService;
	private final ObjectMapper objectMapper;

	public SemanticSearchService(ChunkEmbeddingRepository embeddingRepository, DocumentChunkRepository chunkRepository,
			EmbeddingModel embeddingModel, SimilarityService similarityService, ObjectMapper objectMapper) {

		this.embeddingRepository = embeddingRepository;
		this.chunkRepository = chunkRepository;
		this.embeddingModel = embeddingModel;
		this.similarityService = similarityService;
		this.objectMapper = objectMapper;

		log.info("SemanticSearchService initialized successfully");
	}

	public List<SearchResult> search(Long documentId, String question) throws Exception {

		log.info("Semantic search started for document ID: {}", documentId);

		if (documentId == null) {
			throw new IllegalArgumentException("Document ID cannot be null");
		}

		if (question == null || question.isBlank()) {
			throw new IllegalArgumentException("Question cannot be empty");
		}

		try {

			// Step 1: Generate question embedding using Spring AI
			float[] embedding = embeddingModel.embed(question);

			// Convert float[] into double[]
			double[] questionVector = new double[embedding.length];

			for (int i = 0; i < embedding.length; i++) {
				questionVector[i] = embedding[i];
			}

			log.info("Question embedding generated. Dimensions: {}", questionVector.length);

			// Step 2: Fetch stored embeddings from MySQL
			List<ChunkEmbedding> storedEmbeddings = embeddingRepository.findByDocumentId(documentId);

			if (storedEmbeddings.isEmpty()) {

				log.warn("No embeddings found for document ID: {}", documentId);

				return List.of();
			}

			log.info("Found {} stored embeddings", storedEmbeddings.size());

			List<SearchResult> results = new ArrayList<>();

			// Step 3: Compare embeddings
			for (ChunkEmbedding stored : storedEmbeddings) {

				List<Double> storedVectorList = objectMapper.readValue(stored.getEmbedding(),
						new TypeReference<List<Double>>() {
						});

				double[] storedVector = storedVectorList.stream().mapToDouble(Double::doubleValue).toArray();

				// Validate dimensions
				if (questionVector.length != storedVector.length) {
					throw new IllegalStateException(
							"Embedding dimension mismatch for chunk ID: " + stored.getChunkId());
				}

				// Calculate cosine similarity
				double similarity = similarityService.cosineSimilarity(questionVector, storedVector);

				log.info("Chunk ID: {}, Similarity: {}", stored.getChunkId(), similarity);

				// Step 4: Retrieve original document chunk
				DocumentChunk chunk = chunkRepository.findById(stored.getChunkId())
						.orElseThrow(() -> new RuntimeException("Chunk not found: " + stored.getChunkId()));

				// Step 5: Create search result
				results.add(new SearchResult(stored.getChunkId(), chunk.getChunkText(), similarity));
			}

			// Step 6: Sort results by similarity
			List<SearchResult> topResults = results.stream()
					.sorted(Comparator.comparingDouble(SearchResult::getSimilarity).reversed()).limit(5).toList();

			log.info("Semantic search completed. Top {} chunks found", topResults.size());
			
			topResults.forEach(result ->
		    log.info("Retrieved chunk: {}, Similarity: {}, Text: {}",
		        result.getChunkId(),
		        result.getSimilarity(),
		        result.getChunkText())
		);

			if (!topResults.isEmpty()) {
				log.info("Highest similarity score: {}", topResults.get(0).getSimilarity());
			}

			return topResults;

		} catch (Exception e) {

			log.error("Semantic search failed for document ID: {}", documentId, e);

			throw e;
		}
	}
}