package com.ocean.waterquality.mapper;

import com.ocean.waterquality.entity.SystemLog;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface SystemLogMapper {
    int insert(SystemLog systemLog);
    List<SystemLog> selectByCondition(Map<String, Object> condition);
    int countByCondition(Map<String, Object> condition);
}