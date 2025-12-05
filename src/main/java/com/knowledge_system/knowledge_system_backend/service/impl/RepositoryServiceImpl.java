package com.knowledge_system.knowledge_system_backend.service.impl;

import com.knowledge_system.knowledge_system_backend.entity.Repository;
import com.knowledge_system.knowledge_system_backend.mapper.RepositoryMapper;
import com.knowledge_system.knowledge_system_backend.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RepositoryServiceImpl implements RepositoryService {

    @Autowired
    private RepositoryMapper repositoryMapper;

    @Override
    public List<Repository> getUserRepositories(Long userId) {
        return repositoryMapper.findByUserId(userId);
    }

    @Override
    public Repository getRepositoryById(Long id) {
        return repositoryMapper.findById(id);
    }

    @Override
    public Repository createRepository(Repository repository) {
        // 设置创建时间
        repository.setCreateTime(LocalDateTime.now());

        // 插入到数据库
        repositoryMapper.insert(repository);

        // 返回带有生成ID的实体
        return repository;
    }

    @Override
    public Repository updateRepository(Repository repository) {
        // 检查知识库是否存在且属于当前用户
        Repository existing = repositoryMapper.findById(repository.getId());
        if (existing == null) {
            throw new RuntimeException("知识库不存在");
        }

        // 更新操作
        repositoryMapper.update(repository);
        return repository;
    }

    @Override
    public void deleteRepository(Long id, Long userId) {
        // 检查权限
        Repository repository = repositoryMapper.findById(id);
        if (repository == null) {
            throw new RuntimeException("知识库不存在");
        }
        if (!repository.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此知识库");
        }

        repositoryMapper.delete(id);
    }
}