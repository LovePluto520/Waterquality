package com.ocean.waterquality.mapper;

import com.ocean.waterquality.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {
    int insert(User user);
    int update(User user);
    int delete(Long id);
    User selectById(Long id);
    User selectByUsername(String username);
    List<User> selectByCondition(Map<String, Object> condition);
    int countByCondition(Map<String, Object> condition);
}