package com.knowledge_system.knowledge_system_backend.service.impl;

import com.knowledge_system.knowledge_system_backend.entity.User;
import com.knowledge_system.knowledge_system_backend.mapper.UserMapper;
import com.knowledge_system.knowledge_system_backend.service.UserService;
import com.knowledge_system.knowledge_system_backend.utils.JwtUtil;
import com.knowledge_system.knowledge_system_backend.utils.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordUtil passwordUtil;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    @Transactional
    public Map<String, Object> register(String username, String password, String email) {
        // 1. 检查用户名和邮箱是否已存在
        if (userMapper.findByUsername(username) != null) {
            throw new RuntimeException("用户名已存在");
        }
        if (userMapper.findByEmail(email) != null) {
            throw new RuntimeException("邮箱已注册");
        }

        // 2. 使用BCrypt加密密码
        String encodedPassword = passwordUtil.encodePassword(password);

        // 3. 创建用户对象并保存
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(encodedPassword);
        user.setEmail(email);
        user.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + username);
        user.setCreateTime(LocalDateTime.now());

        userMapper.insert(user);

        // 4. 生成token
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        // 5. 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("tokenType", "Bearer");

        return result;
    }

    @Override
    public Map<String, Object> login(String username, String password) {
        // 1. 根据用户名查找用户
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 2. 使用BCrypt验证密码
        if (!passwordUtil.matches(password, user.getPasswordHash())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 3. 生成token
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        // 4. 更新最后登录时间（可选）
        // user.setLastLoginTime(LocalDateTime.now());
        // userMapper.update(user);

        // 5. 返回结果（擦除敏感信息）
        user.setPasswordHash(null);

        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("tokenType", "Bearer");
        result.put("expiresIn", 86400); // 24小时，单位秒

        return result;
    }

    @Override
    public Map<String, Object> refreshToken(String refreshToken) {
        // 验证刷新令牌
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("无效的刷新令牌");
        }

        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        String username = jwtUtil.getUsernameFromToken(refreshToken);

        // 检查用户是否存在
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 生成新的访问令牌
        String newAccessToken = jwtUtil.generateAccessToken(userId, username);

        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", newAccessToken);
        result.put("tokenType", "Bearer");
        result.put("expiresIn", 86400);

        return result;
    }

    @Override
    public User getUserInfo(Long userId) {
        User user = userMapper.findById(userId);
        if (user != null) {
            user.setPasswordHash(null); // 隐藏密码
        }
        return user;
    }
}