package com.ocean.waterquality.controller;

import com.ocean.waterquality.entity.User;
import com.ocean.waterquality.service.UserService;
import com.ocean.waterquality.utils.JWTUtils;
import com.ocean.waterquality.utils.ResponseUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        User user = userService.selectByUsername(username);
        if (user == null) {
            return ResponseUtils.error(401, "用户名或密码错误");
        }

        if (!userService.verifyPassword(password, user.getPassword())) {
            return ResponseUtils.error(401, "用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            return ResponseUtils.error(401, "账号已被禁用");
        }

        String token = JWTUtils.generateToken(username);
        Map<String, Object> data = Map.of(
                "token", token,
                "user", Map.of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "role", user.getRole(),
                        "status", user.getStatus()
                )
        );

        return ResponseUtils.success(data);
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        if (userService.selectByUsername(user.getUsername()) != null) {
            return ResponseUtils.error("用户名已存在");
        }

        user.setRole("USER");
        user.setStatus(1);
        int result = userService.insert(user);
        if (result > 0) {
            return ResponseUtils.success("注册成功");
        } else {
            return ResponseUtils.error("注册失败");
        }
    }

    @PostMapping("/refresh")
    public Map<String, Object> refreshToken(@RequestHeader("Authorization") String authorization) {
        String token = authorization.substring(7);
        String username = JWTUtils.validateToken(token);
        if (username == null) {
            return ResponseUtils.error(401, "无效的令牌");
        }

        String newToken = JWTUtils.generateToken(username);
        return ResponseUtils.success(Map.of("token", newToken));
    }
}