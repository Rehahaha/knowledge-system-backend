package com.knowledge_system.knowledge_system_backend.controller;


import com.knowledge_system.knowledge_system_backend.entity.Repository;
import com.knowledge_system.knowledge_system_backend.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repository")
public class RepositoryController {

    @Autowired
    private RepositoryService repositoryService;

    @GetMapping("/my")
    public Map<String, Object> getMyRepositories(@RequestParam Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Repository> repos = repositoryService.getUserRepositories(userId);
            response.put("success", true);
            response.put("data", repos);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/create")
    public Map<String, Object> createRepository(@RequestBody Repository repository) {
        Map<String, Object> response = new HashMap<>();
        try {
            Repository created = repositoryService.createRepository(repository);
            response.put("success", true);
            response.put("data", created);
            response.put("message", "知识库创建成功");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }
}
