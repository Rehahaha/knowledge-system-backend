package com.knowledge_system.knowledge_system_backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Repository {
    private Long id;
    private Long userId;           // 所属用户ID
    private String name;           // 知识库名称
    private String description;    // 描述
    private String cover;          // 封面图片URL
    private Boolean isPublic;      // 是否公开
    private LocalDateTime createTime;
}