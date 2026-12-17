package com.ai.doc.service;

import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.stereotype.Component;

import com.ai.doc.dto.SearchResult;

@Component
public class MySqlVectorStore implements VectorStore {

	private final SemanticSearchService semanticSearchService;

	public MySqlVectorStore(SemanticSearchService semanticSearchService) {

		this.semanticSearchService = semanticSearchService;
	}

	@Override
	public List<Document> similaritySearch(SearchRequest request) {

		if (request == null || request.getQuery() == null || request.getQuery().isBlank()) {

			throw new IllegalArgumentException("Search query is required");
		}

		Long documentId = extractDocumentId(request.getFilterExpression());

		try {

			// Reuse existing MySQL semantic search
			List<SearchResult> results = semanticSearchService.search(documentId, request.getQuery());

			// Convert results to Spring AI Documents
			return results.stream().filter(result -> result.getSimilarity() >= request.getSimilarityThreshold())
					.limit(request.getTopK())
					.map(result -> Document.builder().id(String.valueOf(result.getChunkId()))
							.text(result.getChunkText())
							.metadata(Map.of("documentId", documentId.toString(), "chunkId", result.getChunkId()))
							.score(result.getSimilarity()).build())
					.toList();

		} catch (Exception e) {

			throw new IllegalStateException("MySQL vector search failed", e);
		}
	}

	private Long extractDocumentId(Filter.Expression expression) {

		// Require document-specific retrieval
		if (expression == null || expression.type() != Filter.ExpressionType.EQ
				|| !(expression.left() instanceof Filter.Key key) || !(expression.right() instanceof Filter.Value value)
				|| !"documentId".equals(key.key())) {

			throw new IllegalArgumentException("A documentId == 'ID' filter is required");
		}

		try {
			return Long.valueOf(value.value().toString());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid documentId filter", e);
		}
	}

	@Override
	public void add(List<Document> documents) {
		throw new UnsupportedOperationException("Use existing EmbeddingService for document storage");
	}

	@Override
	public void delete(List<String> idList) {
		throw new UnsupportedOperationException("Deletion is not implemented");
	}

	@Override
	public void delete(Filter.Expression filterExpression) {
		throw new UnsupportedOperationException("Filter-based deletion is not implemented");
	}
}