package com.ai.doc.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ai.doc.entity.Document;
import com.ai.doc.service.DocumentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/documents")

public class DocumentController {

	
	
	  private  DocumentService documentService;

	    public DocumentController(DocumentService documentService) {
	        this.documentService = documentService;
	    }


    @PostMapping("/upload")
    public ResponseEntity<Document> upload(
            @RequestParam("file") MultipartFile file)
            throws IOException {

        Document document =
                documentService.upload(file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(document);
    }
}
