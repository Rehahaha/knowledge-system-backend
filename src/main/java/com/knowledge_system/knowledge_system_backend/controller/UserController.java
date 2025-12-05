package com.knowledge_system.knowledge_system_backend.controller;

import com.knowledge_system.knowledge_system_backend.service.UserService;
import com.knowledge_system.knowledge_system_backend.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil; // 注入JwtUtil

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        String email = params.get("email");

        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> result = userService.register(username, password, email);
            response.put("success", true);
            response.put("code", 200);
            response.put("message", "注册成功");
            response.put("data", result);

            // 调试信息
            System.out.println("注册成功，用户: " + username);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("code", 400);
            response.put("message", e.getMessage());
            System.err.println("注册失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> result = userService.login(username, password);
            response.put("success", true);
            response.put("code", 200);
            response.put("message", "登录成功");
            response.put("data", result);

            // 调试信息
            System.out.println("登录成功，用户: " + username);
            System.out.println("返回的Token: " + result.get("accessToken"));
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("code", 401);
            response.put("message", e.getMessage());
            System.err.println("登录失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/refresh-token")
    public Map<String, Object> refreshToken(@RequestBody Map<String, String> params) {
        String refreshToken = params.get("refreshToken");

        Map<String, Object> response = new HashMap<>();
        try {
            Map<String, Object> result = userService.refreshToken(refreshToken);
            response.put("success", true);
            response.put("code", 200);
            response.put("data", result);
        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("code", 401);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @GetMapping("/info")
    public Map<String, Object> getUserInfo(@RequestHeader("Authorization") String authHeader) {
        Map<String, Object> response = new HashMap<>();

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.put("success", false);
            response.put("code", 401);
            response.put("message", "未提供有效的认证信息");
            return response;
        }

        try {
            // 从Authorization头中提取token
            String token = authHeader.substring(7); // 去掉"Bearer "前缀

            // 验证token
            if (!jwtUtil.validateToken(token)) {
                response.put("success", false);
                response.put("code", 401);
                response.put("message", "Token无效或已过期");
                return response;
            }

            // 从token中获取用户ID
            Long userId = jwtUtil.getUserIdFromToken(token);
            System.out.println("获取用户信息，用户ID: " + userId);

            // 获取用户信息
            var user = userService.getUserInfo(userId);
            if (user == null) {
                response.put("success", false);
                response.put("code", 404);
                response.put("message", "用户不存在");
                return response;
            }

            response.put("success", true);
            response.put("code", 200);
            response.put("data", user);
            response.put("message", "获取用户信息成功");

        } catch (Exception e) {
            response.put("success", false);
            response.put("code", 500);
            response.put("message", "服务器错误: " + e.getMessage());
            e.printStackTrace();
        }
        return response;
    }

    // 添加一个检查token有效性的接口
    @PostMapping("/validate-token")
    public Map<String, Object> validateToken(@RequestBody Map<String, String> params) {
        String token = params.get("token");

        Map<String, Object> response = new HashMap<>();
        boolean isValid = jwtUtil.validateToken(token);

        response.put("success", isValid);
        response.put("code", isValid ? 200 : 401);
        response.put("valid", isValid);
        response.put("message", isValid ? "Token有效" : "Token无效");

        if (isValid) {
            try {
                Long userId = jwtUtil.getUserIdFromToken(token);
                String username = jwtUtil.getUsernameFromToken(token);
                response.put("userId", userId);
                response.put("username", username);
            } catch (Exception e) {
                // 忽略解析错误
            }
        }

        return response;
    }

    // 添加一个获取当前用户的简化接口
    @GetMapping("/current")
    public Map<String, Object> getCurrentUser(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        Map<String, Object> response = new HashMap<>();

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.put("success", false);
            response.put("code", 401);
            response.put("message", "请先登录");
            response.put("authenticated", false);
            return response;
        }

        try {
            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                response.put("success", false);
                response.put("code", 401);
                response.put("message", "登录已过期，请重新登录");
                response.put("authenticated", false);
                return response;
            }

            Long userId = jwtUtil.getUserIdFromToken(token);
            var user = userService.getUserInfo(userId);

            if (user != null) {
                response.put("success", true);
                response.put("code", 200);
                response.put("authenticated", true);
                response.put("data", user);
            } else {
                response.put("success", false);
                response.put("code", 404);
                response.put("message", "用户不存在");
                response.put("authenticated", false);
            }

        } catch (Exception e) {
            response.put("success", false);
            response.put("code", 500);
            response.put("message", "服务器错误");
            response.put("authenticated", false);
        }

        return response;
    }
}