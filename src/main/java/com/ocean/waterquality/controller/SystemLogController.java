package com.ocean.waterquality.controller;

import com.ocean.waterquality.mapper.SystemLogMapper;
import com.ocean.waterquality.utils.ResponseUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/system-logs")
public class SystemLogController {

    @Autowired
    private SystemLogMapper systemLogMapper;

    @PostMapping("/list")
    public Map<String, Object> list(@RequestBody Map<String, Object> request) {
        int page = request.getOrDefault("page", 1) instanceof Integer ? (Integer) request.get("page") : 1;
        int size = request.getOrDefault("size", 10) instanceof Integer ? (Integer) request.get("size") : 10;
        int offset = (page - 1) * size;

        request.put("limit", size);
        request.put("offset", offset);

        var data = systemLogMapper.selectByCondition(request);
        int total = systemLogMapper.countByCondition(request);

        return ResponseUtils.success(Map.of(
                "list", data,
                "total", total,
                "page", page,
                "size", size
        ));
    }
}