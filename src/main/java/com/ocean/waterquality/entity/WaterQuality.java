package com.ocean.waterquality.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class WaterQuality {
    private Long id;
    private String seaArea;
    private String province;
    private String city;
    private String stationCode;
    private Double longitude;
    private Double latitude;
    private LocalDateTime monitorTime;
    private Double ph;
    private Double dissolvedOxygen;
    private Double chemicalOxygenDemand;
    private Double inorganicNitrogen;
    private Double activePhosphate;
    private Double petroleum;
    private String waterQualityCategory;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}