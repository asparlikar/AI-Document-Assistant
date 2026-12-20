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

	public List<Document> search(SearchRequest request) throws Exception {

		if (request.getQuery() == null || request.getQuery().isBlank()) {
			throw new IllegalArgumentException("Search query cannot be empty");
		}

		List<SearchResult> results = semanticSearchService.search(request.getQuery());

		return results.stream().filter(result -> result.getSimilarity() >= request.getSimilarityThreshold())
				.limit(request.getTopK()).map(result -> new Document(result.getChunkText(),
						Map.of("chunkId", result.getChunkId(), "similarity", result.getSimilarity())))
				.toList();
	}
}