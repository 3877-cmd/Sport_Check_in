package com.sport.mapper;

import com.sport.entity.Points;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface PointsMapper {
    List<Points> selectRankingList(@Param("limit") Integer limit);
    Points selectByUserId(Long userId);
    int insert(Points points);
    int update(Points points);
    int updatePoints(@Param("userId") Long userId, @Param("points") Integer points);
    
    // Dashboard 统计
    Long sumTotalPoints();
    List<Map<String, Object>> selectTopPoints(@Param("limit") Integer limit);
}

