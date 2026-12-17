
package com.ai.doc.dto;

public class SearchResult {

    private Long chunkId;
    private String chunkText;
    private double similarity;

    public SearchResult(Long chunkId, String chunkText, double similarity) {
        this.chunkId = chunkId;
        this.chunkText = chunkText;
        this.similarity = similarity;
    }

    public Long getChunkId() {
        return chunkId;
    }

    public String getChunkText() {
        return chunkText;
    }

    public double getSimilarity() {
        return similarity;
    }
}
