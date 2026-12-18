package com.ai.doc.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.ai.doc.entity.Document;
import com.ai.doc.repository.DocumentRepository;
import com.ai.doc.service.AiChatService;
import com.ai.doc.service.RagService;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

	private final AiChatService aiChatService;
	private final RagService ragService;

	DocumentRepository documentRepository;

	public AiChatController(AiChatService aiChatService, RagService ragService, DocumentRepository documentRepository) {

		this.aiChatService = aiChatService;
		this.ragService = ragService;
		this.documentRepository = documentRepository;
	}

	@GetMapping("/{documentId}/ask")
	public ResponseEntity<String> askDocumentQuestion(@PathVariable Long documentId, @RequestParam String question)
			throws Exception {

		// Check the document exists
		if (!documentRepository.existsById(documentId)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document not found with ID: " + documentId);
		}

		// Check the question isn't empty
		if (question == null || question.isBlank()) {
			return ResponseEntity.badRequest().body("Question cannot be empty");
		}

		String answer = ragService.askDocument(documentId, question);
		return ResponseEntity.ok(answer);
	}
}