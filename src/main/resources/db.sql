-- 创建数据库
CREATE DATABASE IF NOT EXISTS waterquality CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE waterquality;

-- 海洋水质监测数据表
CREATE TABLE IF NOT EXISTS water_quality (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sea_area VARCHAR(255) NOT NULL COMMENT '海区',
    province VARCHAR(255) NOT NULL COMMENT '省份',
    city VARCHAR(255) NOT NULL COMMENT '城市',
    station_code VARCHAR(255) NOT NULL COMMENT '点位编码',
    longitude DECIMAL(10, 2) NOT NULL COMMENT '实测经度',
    latitude DECIMAL(10, 2) NOT NULL COMMENT '实测纬度',
    monitor_time DATETIME NOT NULL COMMENT '监测时间',
    ph DOUBLE COMMENT 'pH值',
    dissolved_oxygen DOUBLE COMMENT '溶解氧含量',
    chemical_oxygen_demand DOUBLE COMMENT '化学需氧量(COD)',
    inorganic_nitrogen DOUBLE COMMENT '无机氮浓度',
    active_phosphate DOUBLE COMMENT '活性磷酸盐浓度',
    petroleum DOUBLE COMMENT '石油类含量',
    water_quality_category VARCHAR(50) COMMENT '水质类别',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_sea_area (sea_area),
    INDEX idx_province (province),
    INDEX idx_city (city),
    INDEX idx_station_code (station_code),
    INDEX idx_monitor_time (monitor_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='海洋水质监测数据表';

-- 用户信息表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密存储)',
    role VARCHAR(20) NOT NULL COMMENT '角色类型(ADMIN/USER)',
    status INT DEFAULT 1 COMMENT '账号状态(1:启用,0:禁用)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 系统操作日志表
CREATE TABLE IF NOT EXISTS system_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation VARCHAR(255) NOT NULL COMMENT '操作内容',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    result INT DEFAULT 1 COMMENT '操作结果(1:成功,0:失败)',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_user_id (user_id),
    INDEX idx_username (username),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作日志表';

-- 插入默认管理员用户
INSERT INTO user (username, password, role, status) VALUES ('admin', '$2a$10$e1XJZ4mW1B8VQJ9f5v7GfeW8e7g7e7g7e7g7e7g7e7g7e7g7e7g7', 'ADMIN', 1);
