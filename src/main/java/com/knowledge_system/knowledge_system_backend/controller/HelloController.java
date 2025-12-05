package com.knowledge_system.knowledge_system_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController // 标记这是一个提供REST API的控制器
@RequestMapping("/api") // 所有接口路径以 /api 开头
public class HelloController {

    @GetMapping("/hello") // 对应 GET /api/hello 请求
    public String hello() {
        return "你好我们成功了!";
    }
}