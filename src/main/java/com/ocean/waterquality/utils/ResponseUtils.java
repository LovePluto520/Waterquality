package com.ocean.waterquality.utils;

import java.util.HashMap;
import java.util.Map;

public class ResponseUtils {
    public static Map<String, Object> success(Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "success");
        response.put("data", data);
        return response;
    }

    public static Map<String, Object> success() {
        return success(null);
    }

    public static Map<String, Object> error(int code, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("message", message);
        response.put("data", null);
        return response;
    }

    public static Map<String, Object> error(String message) {
        return error(400, message);
    }

    public static Map<String, Object> error() {
        return error(500, "Internal server error");
    }
}