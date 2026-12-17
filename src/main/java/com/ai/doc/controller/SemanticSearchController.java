
package com.ai.doc.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.ai.doc.dto.SearchResult;
import com.ai.doc.service.SemanticSearchService;

@RestController
@RequestMapping("/api/search")
public class SemanticSearchController {

    private final SemanticSearchService searchService;

    public SemanticSearchController(
            SemanticSearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/{documentId}")
    public List<SearchResult> search(
            @PathVariable Long documentId,
            @RequestParam String question) throws Exception {

        return searchService.search(documentId, question);
    }
}
