package com.knowledge_system.knowledge_system_backend.service.impl;

import com.knowledge_system.knowledge_system_backend.entity.Document;
import com.knowledge_system.knowledge_system_backend.entity.Tag;
import com.knowledge_system.knowledge_system_backend.mapper.DocumentMapper;
import com.knowledge_system.knowledge_system_backend.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DocumentServiceImpl implements DocumentService {

    @Autowired
    private DocumentMapper documentMapper;

    @Override
    public List<Document> getDocumentsByRepoId(Long repoId) {
        List<Document> documents = documentMapper.findByRepoId(repoId);
        // 为每个文档加载标签
        for (Document doc : documents) {
            List<Tag> tags = documentMapper.findTagsByDocumentId(doc.getId());
            doc.setTags(tags);
        }
        return documents;
    }

    @Override
    public Document getDocumentById(Long id) {
        Document document = documentMapper.findById(id);
        if (document != null) {
            List<Tag> tags = documentMapper.findTagsByDocumentId(id);
            document.setTags(tags);
        }
        return document;
    }

    @Override
    @Transactional
    public Document createDocument(Document document, List<String> tagNames) {
        // 设置基础信息
        document.setCreateTime(LocalDateTime.now());
        document.setUpdateTime(LocalDateTime.now());
        document.setStatus(1); // 草稿状态

        // 插入文档
        documentMapper.insert(document);

        // 处理标签
        if (tagNames != null && !tagNames.isEmpty()) {
            for (String tagName : tagNames) {
                addTagToDocument(document.getId(), tagName);
            }
        }

        return document;
    }

    @Override
    @Transactional
    public Document updateDocument(Document document, List<String> tagNames) {
        // 检查文档是否存在
        Document existing = documentMapper.findById(document.getId());
        if (existing == null) {
            throw new RuntimeException("文档不存在");
        }

        // 更新文档
        document.setUpdateTime(LocalDateTime.now());
        documentMapper.update(document);

        // 更新标签（先清空旧的，再添加新的）
        if (tagNames != null) {
            updateDocumentTags(document.getId(), tagNames);
        }

        return getDocumentById(document.getId());
    }

    @Override
    @Transactional
    public void deleteDocument(Long id) {
        Document document = documentMapper.findById(id);
        if (document == null) {
            throw new RuntimeException("文档不存在");
        }
        documentMapper.delete(id);
    }

    @Override
    @Transactional
    public void updateDocumentStatus(Long id, Integer status) {
        Document document = documentMapper.findById(id);
        if (document == null) {
            throw new RuntimeException("文档不存在");
        }

        document.setStatus(status);
        document.setUpdateTime(LocalDateTime.now());
        documentMapper.update(document);
    }

    @Override
    @Transactional
    public Tag addTagToDocument(Long documentId, String tagName) {
        // 查找或创建标签
        Tag tag = new Tag();
        tag.setName(tagName);
        tag.setColor(generateTagColor(tagName));

        documentMapper.insertOrUpdateTag(tag);

        // 关联文档和标签
        documentMapper.linkTag(documentId, tag.getId());

        return tag;
    }

    @Override
    @Transactional
    public void removeTagFromDocument(Long documentId, Long tagId) {
        documentMapper.unlinkTag(documentId, tagId);
    }

    @Override
    public List<Tag> getDocumentTags(Long documentId) {
        return documentMapper.findTagsByDocumentId(documentId);
    }

    /**
     * 更新文档标签
     */
    private void updateDocumentTags(Long documentId, List<String> tagNames) {
        // 获取当前标签
        List<Tag> currentTags = documentMapper.findTagsByDocumentId(documentId);

        // 移除不再需要的标签
        for (Tag tag : currentTags) {
            if (!tagNames.contains(tag.getName())) {
                documentMapper.unlinkTag(documentId, tag.getId());
            }
        }

        // 添加新标签
        for (String tagName : tagNames) {
            boolean exists = currentTags.stream()
                    .anyMatch(tag -> tag.getName().equals(tagName));
            if (!exists) {
                addTagToDocument(documentId, tagName);
            }
        }
    }

    /**
     * 根据标签名生成颜色
     */
    private String generateTagColor(String tagName) {
        String[] colors = {
                "#409EFF", "#67C23A", "#E6A23C",
                "#F56C6C", "#909399", "#B37FEB"
        };
        int hash = tagName.hashCode();
        int index = Math.abs(hash) % colors.length;
        return colors[index];
    }
}