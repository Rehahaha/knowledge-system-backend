// com/knowledge_system/knowledge_system_backend/service/RepositoryService.java
package com.knowledge_system.knowledge_system_backend.service;

import com.knowledge_system.knowledge_system_backend.entity.Repository;
import java.util.List;

public interface RepositoryService {
    List<Repository> getUserRepositories(Long userId);

    Repository getRepositoryById(Long id);

    Repository createRepository(Repository repository);

    Repository updateRepository(Repository repository);

    void deleteRepository(Long id, Long userId);
}