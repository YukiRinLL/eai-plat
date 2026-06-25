package com.eaiextend.controller;

import com.eaiextend.bean.HttpRequestResult;
import com.eaiextend.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 
 * 提供 JWT Token 获取接口
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private JwtUtils jwtUtils;

    @PostMapping("/token")
    public Map<String, Object> getToken(@RequestBody Map<String, Object> params) {
        String username = (String) params.get("username");
        String password = (String) params.get("password");

        if (username == null || password == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("message", "Invalid credentials");
            return error;
        }

        if ("admin".equals(username) && "admin123".equals(password)) {
            return jwtUtils.generateToken(username);
        }

        Map<String, Object> error = new HashMap<>();
        error.put("code", 401);
        error.put("message", "Unauthorized");
        return error;
    }

    @GetMapping("/verify")
    public HttpRequestResult verifyToken(@RequestParam("token") String token) {
        boolean isValid = jwtUtils.validateToken(token);
        if (isValid) {
            return HttpRequestResult.success();
        } else {
            return HttpRequestResult.error(401, "Invalid token");
        }
    }
}