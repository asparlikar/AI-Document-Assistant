package com.ai.doc.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.stereotype.Service;

@Service
public class RagService {

	private static final Logger log = LoggerFactory.getLogger(RagService.class);

	private final MySqlVectorRetriever vectorRetriever;
	private final AiChatService aiChatService;

	public RagService(MySqlVectorRetriever vectorRetriever, AiChatService aiChatService) {

		this.vectorRetriever = vectorRetriever;
		this.aiChatService = aiChatService;
	}

	public String askDocument(String question) throws Exception {

	

		// Step 1: Build search request
		SearchRequest request = SearchRequest.builder().query(question).topK(5).similarityThreshold(0.0).build();

		// Step 2: Retrieve documents
		List<Document> documents = vectorRetriever.search(request);

		if (documents.isEmpty()) {
			return "No relevant information found in the document.";
		}

		// Step 3: Generate answer
		String answer = aiChatService.askDocumentWithAdvisor(question);

		log.info("RAG request completed successfully , we are using advisor");

		return answer;
	}
}