-- 创建water_quality表（如果不存在）
CREATE TABLE IF NOT EXISTS water_quality (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sea_area VARCHAR(255),
    province VARCHAR(255),
    city VARCHAR(255),
    station_code VARCHAR(255),
    longitude FLOAT,
    latitude FLOAT,
    monitor_time DATE,
    ph FLOAT,
    dissolved_oxygen FLOAT,
    chemical_oxygen_demand FLOAT,
    inorganic_nitrogen FLOAT,
    active_phosphate FLOAT,
    petroleum FLOAT,
    water_quality_category VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 清空表数据（可选）
-- TRUNCATE TABLE water_quality;

-- 导入CSV文件
LOAD DATA INFILE 'D:/Project/毕设/crawler/water_quality_data.csv'
INTO TABLE water_quality
FIELDS TERMINATED BY ','
ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS
(sea_area, province, city, station_code, longitude, latitude, monitor_time, ph, dissolved_oxygen, chemical_oxygen_demand, inorganic_nitrogen, active_phosphate, petroleum, water_quality_category);

-- 查看导入结果
SELECT COUNT(*) FROM water_quality;
