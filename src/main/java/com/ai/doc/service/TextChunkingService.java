
package com.ai.doc.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Service;

@Service
public class TextChunkingService {

	private static final Logger log = LoggerFactory.getLogger(TextChunkingService.class);

	private final TokenTextSplitter tokenTextSplitter;

	public TextChunkingService() {
		this.tokenTextSplitter = TokenTextSplitter.builder().withChunkSize(500).withChunkOverlap(100).build();
	}

	public List<String> splitText(String text) {

		log.info("Starting token-based text splitting");

		Document document = new Document(text);

		List<Document> chunks = tokenTextSplitter.apply(List.of(document));

		List<String> chunkTexts = chunks.stream().map(Document::getText).toList();

		log.info("Token splitting completed. Total chunks: {}", chunkTexts.size());

		return chunkTexts;
	}
}
