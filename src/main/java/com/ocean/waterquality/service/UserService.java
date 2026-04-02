package com.ocean.waterquality.service;

import com.ocean.waterquality.entity.User;
import com.ocean.waterquality.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public int insert(User user) {
        // 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userMapper.insert(user);
    }

    public int update(User user) {
        // 如果密码不为空，加密后更新
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        return userMapper.update(user);
    }

    public User selectByUsername(String username) {
        System.out.println("Selecting user by username: " + username);
        User user = userMapper.selectByUsername(username);
        System.out.println("User found: " + user);
        return user;
    }

    public boolean verifyPassword(String rawPassword, String encodedPassword) {
        System.out.println("Verifying password: raw=" + rawPassword + ", encoded=" + encodedPassword);
        // 检查密码是否已经是BCrypt格式
        if (encodedPassword.startsWith("$2a$")) {
            boolean result = passwordEncoder.matches(rawPassword, encodedPassword);
            System.out.println("BCrypt verification result: " + result);
            return result;
        } else {
            // 处理明文密码的情况
            boolean result = rawPassword.equals(encodedPassword);
            System.out.println("Plaintext verification result: " + result);
            return result;
        }
    }

    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }
}