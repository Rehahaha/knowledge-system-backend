package com.knowledge_system.knowledge_system_backend.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class Document {
    private Long id;
    private Long repoId;           // 所属知识库ID
    private String title;          // 文档标题
    private String content;        // Markdown内容
    private Long creatorId;        // 创建者ID
    private Long lastEditorId;     // 最后编辑者ID
    private Integer status;        // 状态：1草稿 2发布 3归档
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联字段（用于前端展示）
    private String creatorName;
    private String lastEditorName;
    private List<Tag> tags;
}

