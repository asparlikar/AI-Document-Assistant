package com.ai.doc.controller;

import org.springframework.web.bind.annotation.*;

import com.ai.doc.service.AiChatService;
import com.ai.doc.service.RagService;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

	private final AiChatService aiChatService;
	private final RagService ragService;

	public AiChatController(AiChatService aiChatService, RagService ragService) {

		this.aiChatService = aiChatService;
		this.ragService = ragService;
	}

	// General AI chat (without document retrieval)
//    @GetMapping("/chat")
//    public String chat(@RequestParam String question) {
//        return aiChatService.askQuestion(question);
//    }

	// Document-based RAG chat
	@GetMapping("/{documentId}/ask")
	public String askDocumentQuestion(@PathVariable Long documentId, @RequestParam String question) throws Exception {

		return ragService.askDocument(documentId, question);
	}
}