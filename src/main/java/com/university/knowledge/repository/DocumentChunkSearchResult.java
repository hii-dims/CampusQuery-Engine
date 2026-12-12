package com.university.knowledge.repository;

public interface DocumentChunkSearchResult {

    Long getId();

    String getContent();

    Integer getChunkIndex();

    Long getDocumentId();

    String getDocumentTitle();
}
