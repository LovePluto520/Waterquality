package com.ocean.waterquality.controller;

import com.ocean.waterquality.entity.User;
import com.ocean.waterquality.mapper.UserMapper;
import com.ocean.waterquality.service.UserService;
import com.ocean.waterquality.utils.ResponseUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class UserController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private UserMapper userMapper;

    @PostMapping("/list")
    public Map<String, Object> list(@RequestBody Map<String, Object> request) {
        int page = request.getOrDefault("page", 1) instanceof Integer ? (Integer) request.get("page") : 1;
        int size = request.getOrDefault("size", 10) instanceof Integer ? (Integer) request.get("size") : 10;
        int offset = (page - 1) * size;

        request.put("limit", size);
        request.put("offset", offset);

        var data = userMapper.selectByCondition(request);
        int total = userMapper.countByCondition(request);

        return ResponseUtils.success(Map.of(
                "list", data,
                "total", total,
                "page", page,
                "size", size
        ));
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody User user) {
        if (userMapper.selectByUsername(user.getUsername()) != null) {
            return ResponseUtils.error("用户名已存在");
        }

        int result = userService.insert(user);
        if (result > 0) {
            return ResponseUtils.success("添加成功");
        } else {
            return ResponseUtils.error("添加失败");
        }
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody User user) {
        int result = userService.update(user);
        if (result > 0) {
            return ResponseUtils.success("更新成功");
        } else {
            return ResponseUtils.error("更新失败");
        }
    }

    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestBody Map<String, Long> request) {
        Long id = request.get("id");
        int result = userMapper.delete(id);
        if (result > 0) {
            return ResponseUtils.success("删除成功");
        } else {
            return ResponseUtils.error("删除失败");
        }
    }

    @GetMapping("/get/{id}")
    public Map<String, Object> get(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            return ResponseUtils.success(user);
        } else {
            return ResponseUtils.error("用户不存在");
        }
    }

    @PostMapping("/reset-password")
    public Map<String, Object> resetPassword(@RequestBody Map<String, Object> request) {
        Long id = (Long) request.get("id");
        String newPassword = (String) request.get("newPassword");

        User user = userMapper.selectById(id);
        if (user == null) {
            return ResponseUtils.error("用户不存在");
        }

        user.setPassword(newPassword);
        int result = userService.update(user);
        if (result > 0) {
            return ResponseUtils.success("密码重置成功");
        } else {
            return ResponseUtils.error("密码重置失败");
        }
    }
}