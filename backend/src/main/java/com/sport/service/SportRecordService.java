package com.sport.service;

import com.sport.common.PageResult;
import com.sport.entity.SportRecord;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface SportRecordService {
    List<SportRecord> selectByUserId(Long userId, Date startDate, Date endDate);
    PageResult selectAll(Integer page, Integer size, Long userId, Date startDate, Date endDate);
    SportRecord selectById(Long id);
    int insert(SportRecord record);
    int deleteById(Long id);
    List<Map<String, Object>> getWeeklyStats(Long userId);
    List<Map<String, Object>> getMonthlyStats(Long userId);
    Map<String, Object> getTodayStats(Long userId);
}

