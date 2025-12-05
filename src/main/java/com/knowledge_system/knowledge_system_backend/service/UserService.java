package com.knowledge_system.knowledge_system_backend.service;

import com.knowledge_system.knowledge_system_backend.entity.User;

import java.util.Map;

public interface UserService {

    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码
     * @param email 邮箱
     * @return 包含用户信息和token的Map
     */
    Map<String, Object> register(String username, String password, String email);

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 包含用户信息和token的Map
     */
    Map<String, Object> login(String username, String password);

    /**
     * 刷新访问令牌
     * @param refreshToken 刷新令牌
     * @return 新的访问令牌
     */
    Map<String, Object> refreshToken(String refreshToken);

    /**
     * 获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    User getUserInfo(Long userId);
}