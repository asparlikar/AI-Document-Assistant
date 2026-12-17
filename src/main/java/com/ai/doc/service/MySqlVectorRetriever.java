package com.ai.doc.service;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.stereotype.Service;

import com.ai.doc.dto.SearchResult;

@Service
public class MySqlVectorRetriever {

	private final SemanticSearchService semanticSearchService;

	public MySqlVectorRetriever(SemanticSearchService semanticSearchService) {

		this.semanticSearchService = semanticSearchService;
	}

	public List<Document> search(Long documentId, SearchRequest request) throws Exception {

		if (documentId == null) {
			throw new IllegalArgumentException("Document ID cannot be null");
		}

		if (request.getQuery() == null || request.getQuery().isBlank()) {
			throw new IllegalArgumentException("Search query cannot be empty");
		}

		// Existing MySQL semantic search
		List<SearchResult> results = semanticSearchService.search(documentId, request.getQuery());

		// Convert results into Spring AI Documents
		return results.stream().filter(result -> result.getSimilarity() >= request.getSimilarityThreshold())
				.limit(request.getTopK()).map(result -> new Document(result.getChunkText(), Map.of("documentId",
						documentId, "chunkId", result.getChunkId(), "similarity", result.getSimilarity())))
				.toList();
	}
}