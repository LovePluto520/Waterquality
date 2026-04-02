package com.ocean.waterquality.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SystemLog {
    private Long id;
    private Long userId;
    private String username;
    private String operation;
    private String ipAddress;
    private Integer result;
    private LocalDateTime createTime;
}