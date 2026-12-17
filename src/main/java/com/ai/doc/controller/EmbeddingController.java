package com.ai.doc.controller;

import com.ai.doc.service.EmbeddingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/embeddings")
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    public EmbeddingController(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @PostMapping("/{documentId}")
    public String generateEmbeddings(@PathVariable Long documentId)
            throws Exception {

        embeddingService.embedDocumentChunks(documentId);

        return "Embeddings generated successfully";
    }
}