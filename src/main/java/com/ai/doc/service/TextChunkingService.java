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
		this.tokenTextSplitter = TokenTextSplitter.builder().withChunkSize(200) // was 500; fits the embedding model's
																				// ~256 token limit
				.withChunkOverlap(40) // was 100 (keep only if your version supports it, as it did before)
				.build();
	}

	public List<String> splitText(String text) {

		log.info("Starting token-based text splitting");

		// Clean first, so whitespace runs and ligatures don't distort chunk sizes
		String cleaned = cleanText(text);
		log.info("Text length before cleaning: {}, after: {}", text.length(), cleaned.length());

		Document document = new Document(cleaned);

		List<Document> chunks = tokenTextSplitter.apply(List.of(document));

		List<String> chunkTexts = chunks.stream().map(Document::getText).map(String::trim).filter(t -> !t.isEmpty())
				.toList();

		log.info("Token splitting completed. Total chunks: {}", chunkTexts.size());

		return chunkTexts;
	}

	private String cleanText(String text) {
		return text.replace("\uFB01", "fi").replace("\uFB02", "fl").replace("\uFB00", "ff").replace("\uFB03", "ffi")
				.replace("\uFB04", "ffl").replace("\u2019", "'").replace("\u201C", "\"").replace("\u201D", "\"")
				.replaceAll("[ \\t\\u00A0]+", " ") // collapse the huge space runs
				.replaceAll("\\s*\\n\\s*", "\n").replaceAll("\n{3,}", "\n\n").trim();
	}
}