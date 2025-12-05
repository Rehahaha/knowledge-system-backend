package com.knowledge_system.knowledge_system_backend.controller;

import com.knowledge_system.knowledge_system_backend.entity.Document;
import com.knowledge_system.knowledge_system_backend.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/document")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    /**
     * 获取知识库下的所有文档
     */
    @GetMapping("/list/{repoId}")
    public Map<String, Object> getDocumentsByRepo(@PathVariable Long repoId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Document> documents = documentService.getDocumentsByRepoId(repoId);
            response.put("success", true);
            response.put("data", documents);
            response.put("total", documents.size());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * 获取单个文档详情
     */
    @GetMapping("/{id}")
    public Map<String, Object> getDocument(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Document document = documentService.getDocumentById(id);
            if (document == null) {
                response.put("success", false);
                response.put("message", "文档不存在");
            } else {
                response.put("success", true);
                response.put("data", document);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * 创建新文档
     */
    @PostMapping("/create")
    public Map<String, Object> createDocument(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 解析文档数据
            Document document = new Document();
            document.setRepoId(Long.valueOf(request.get("repoId").toString()));
            document.setTitle(request.get("title").toString());
            document.setContent(request.get("content").toString());
            document.setCreatorId(Long.valueOf(request.get("creatorId").toString()));
            document.setLastEditorId(Long.valueOf(request.get("creatorId").toString()));

            // 解析标签
            @SuppressWarnings("unchecked")
            List<String> tags = (List<String>) request.get("tags");

            // 创建文档
            Document created = documentService.createDocument(document, tags);
            response.put("success", true);
            response.put("data", created);
            response.put("message", "文档创建成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 更新文档
     */
    @PutMapping("/update/{id}")
    public Map<String, Object> updateDocument(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 解析文档数据
            Document document = new Document();
            document.setId(id);
            document.setTitle(request.get("title").toString());
            document.setContent(request.get("content").toString());
            document.setLastEditorId(Long.valueOf(request.get("editorId").toString()));

            if (request.containsKey("status")) {
                document.setStatus(Integer.valueOf(request.get("status").toString()));
            }

            // 解析标签
            @SuppressWarnings("unchecked")
            List<String> tags = (List<String>) request.get("tags");

            // 更新文档
            Document updated = documentService.updateDocument(document, tags);
            response.put("success", true);
            response.put("data", updated);
            response.put("message", "文档更新成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 删除文档
     */
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> deleteDocument(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            documentService.deleteDocument(id);
            response.put("success", true);
            response.put("message", "文档删除成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * 更新文档状态
     */
    @PutMapping("/status/{id}")
    public Map<String, Object> updateDocumentStatus(@PathVariable Long id, @RequestParam Integer status) {
        Map<String, Object> response = new HashMap<>();
        try {
            documentService.updateDocumentStatus(id, status);
            response.put("success", true);
            response.put("message", "状态更新成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * 为文档添加标签
     */
    @PostMapping("/{docId}/tags")
    public Map<String, Object> addTag(@PathVariable Long docId, @RequestParam String tagName) {
        Map<String, Object> response = new HashMap<>();
        try {
            var tag = documentService.addTagToDocument(docId, tagName);
            response.put("success", true);
            response.put("data", tag);
            response.put("message", "标签添加成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    /**
     * 获取文档标签
     */
    @GetMapping("/{docId}/tags")
    public Map<String, Object> getTags(@PathVariable Long docId) {
        Map<String, Object> response = new HashMap<>();
        try {
            var tags = documentService.getDocumentTags(docId);
            response.put("success", true);
            response.put("data", tags);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }
}
