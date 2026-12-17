package com.ai.doc;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.ai.doc.service.EmbeddingService;

@SpringBootApplication
public class DocumentAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(DocumentAssistantApplication.class, args);
    }
  
}