package com.knowledge_system.knowledge_system_backend.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data // Lombok注解，自动生成getter, setter, toString等方法
public class User {
    private Long id; // 用户ID
    private String username; // 用户名
    private String passwordHash; // 加密后的密码（注意：这里命名是驼峰，对应数据库的password_hash）
    private String email; // 邮箱
    private String avatar; // 头像链接
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime;
}
