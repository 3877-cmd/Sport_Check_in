package com.sport.mapper;

import com.sport.entity.SportRecord;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface SportRecordMapper {
    List<SportRecord> selectByUserId(@Param("userId") Long userId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);
    List<SportRecord> selectAll(@Param("userId") Long userId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);
    SportRecord selectById(Long id);
    int insert(SportRecord record);
    int deleteById(Long id);
    
    // 统计相关
    List<Map<String, Object>> selectWeeklyStats(@Param("userId") Long userId);
    List<Map<String, Object>> selectMonthlyStats(@Param("userId") Long userId);
    Integer selectTodayTotalDuration(@Param("userId") Long userId);
    Integer selectTodayTotalCalories(@Param("userId") Long userId);
    
    // Dashboard 统计
    Long count();
    Long countToday();
    Long countByDate(@Param("date") String date);
    List<Map<String, Object>> selectSportTypeDistribution();
    
    // 推荐算法相关
    List<Map<String, Object>> selectSportTypeCountByUserIds(@Param("userIds") List<Long> userIds);
    List<Map<String, Object>> selectPopularSportTypes(@Param("limit") Integer limit);
}

