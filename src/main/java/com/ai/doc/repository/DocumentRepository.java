package com.ai.doc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ai.doc.entity.Document;

@Repository
public interface DocumentRepository
        extends JpaRepository<Document, Long> {
	boolean existsByContentHash(String contentHash);
}