package com.ai.doc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ai.doc.entity.DocumentChunk;

public interface DocumentChunkRepository
        extends JpaRepository<DocumentChunk, Long> {
	List<DocumentChunk> findByDocument_IdOrderByChunkIndexAsc(Long documentId);
}