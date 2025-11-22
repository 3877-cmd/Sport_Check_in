package com.sport.controller;

import com.sport.common.Result;
import com.sport.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private SportRecordMapper sportRecordMapper;
    
    @Autowired
    private ChallengeMapper challengeMapper;
    
    @Autowired
    private PointsMapper pointsMapper;
    
    @Autowired
    private NewsMapper newsMapper;
    
    @Autowired
    private NoticeMapper noticeMapper;
    
    /**
     * 获取概览统计
     */
    @GetMapping("/overview")
    public Result getOverview() {
        Map<String, Object> data = new HashMap<>();
        
        // 总用户数
        Long totalUsers = userMapper.count();
        data.put("totalUsers", totalUsers != null ? totalUsers : 0);
        
        // 今日打卡数
        Long todayCheckins = sportRecordMapper.countToday();
        data.put("todayCheckins", todayCheckins != null ? todayCheckins : 0);
        
        // 进行中挑战数
        Long activeChallenges = challengeMapper.countActive();
        data.put("activeChallenges", activeChallenges != null ? activeChallenges : 0);
        
        // 总积分
        Long totalPoints = pointsMapper.sumTotalPoints();
        data.put("totalPoints", totalPoints != null ? totalPoints : 0);
        
        // 今日新增用户
        Long todayNewUsers = userMapper.countToday();
        data.put("todayNewUsers", todayNewUsers != null ? todayNewUsers : 0);
        
        // 总打卡记录数
        Long totalRecords = sportRecordMapper.count();
        data.put("totalRecords", totalRecords != null ? totalRecords : 0);
        
        return Result.success(data);
    }
    
    /**
     * 获取最近7天的打卡趋势
     */
    @GetMapping("/checkin-trend")
    public Result getCheckinTrend() {
        List<Map<String, Object>> data = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            calendar.setTime(new Date());
            calendar.add(Calendar.DAY_OF_MONTH, -i);
            String date = sdf.format(calendar.getTime());
            
            Long count = sportRecordMapper.countByDate(date);
            
            Map<String, Object> item = new HashMap<>();
            item.put("date", date);
            item.put("count", count != null ? count : 0);
            data.add(item);
        }
        
        return Result.success(data);
    }
    
    /**
     * 获取运动类型分布
     */
    @GetMapping("/sport-type-distribution")
    public Result getSportTypeDistribution() {
        List<Map<String, Object>> data = sportRecordMapper.selectSportTypeDistribution();
        return Result.success(data);
    }
    
    /**
     * 获取最近30天的用户增长趋势
     */
    @GetMapping("/user-growth")
    public Result getUserGrowth() {
        List<Map<String, Object>> data = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        for (int i = 29; i >= 0; i--) {
            calendar.setTime(new Date());
            calendar.add(Calendar.DAY_OF_MONTH, -i);
            String date = sdf.format(calendar.getTime());
            
            Long count = userMapper.countByDate(date);
            
            Map<String, Object> item = new HashMap<>();
            item.put("date", date);
            item.put("count", count != null ? count : 0);
            data.add(item);
        }
        
        return Result.success(data);
    }
    
    /**
     * 获取积分排行榜Top10
     */
    @GetMapping("/top-points")
    public Result getTopPoints() {
        List<Map<String, Object>> data = pointsMapper.selectTopPoints(10);
        return Result.success(data);
    }
}

