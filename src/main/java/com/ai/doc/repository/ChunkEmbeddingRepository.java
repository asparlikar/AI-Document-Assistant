
package com.ai.doc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.ai.doc.entity.ChunkEmbedding;

public interface ChunkEmbeddingRepository
        extends JpaRepository<ChunkEmbedding, Long> {

    Optional<ChunkEmbedding> findByChunkId(Long chunkId);

    List<ChunkEmbedding> findByDocumentId(Long documentId);
    
    @Transactional
    void deleteByDocumentId(Long documentId);
}
