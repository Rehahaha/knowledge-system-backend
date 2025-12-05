package com.knowledge_system.knowledge_system_backend.service;


import com.knowledge_system.knowledge_system_backend.entity.Document;
import com.knowledge_system.knowledge_system_backend.entity.Tag;

import java.util.List;

public interface DocumentService {

    // 文档管理
    List<Document> getDocumentsByRepoId(Long repoId);
    Document getDocumentById(Long id);
    Document createDocument(Document document, List<String> tagNames);
    Document updateDocument(Document document, List<String> tagNames);
    void deleteDocument(Long id);
    void updateDocumentStatus(Long id, Integer status);

    // 标签管理
    Tag addTagToDocument(Long documentId, String tagName);
    void removeTagFromDocument(Long documentId, Long tagId);
    List<Tag> getDocumentTags(Long documentId);
}