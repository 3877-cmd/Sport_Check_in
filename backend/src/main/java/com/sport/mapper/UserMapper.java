package com.sport.mapper;

import com.sport.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface UserMapper {
    List<User> selectAll(@Param("username") String username, @Param("nickname") String nickname);
    User selectById(Long id);
    User selectByUsername(String username);
    int insert(User user);
    int update(User user);
    int deleteById(Long id);
    int updatePoints(@Param("userId") Long userId, @Param("points") Integer points);
    int updateLevel(@Param("userId") Long userId, @Param("level") Integer level);
    
    // Dashboard 统计
    Long count();
    Long countToday();
    Long countByDate(@Param("date") String date);
}

