package com.sport.service.impl;

import com.sport.entity.SportRecord;
import com.sport.mapper.SportRecordMapper;
import com.sport.mapper.SportTypeMapper;
import com.sport.mapper.UserMapper;
import com.sport.mapper.PointsMapper;
import com.sport.mapper.PointsRecordMapper;
import com.sport.mapper.LevelRuleMapper;
import com.sport.service.SportRecordService;
import com.sport.entity.SportType;
import com.sport.entity.User;
import com.sport.entity.Points;
import com.sport.entity.PointsRecord;
import com.sport.entity.LevelRule;
import com.sport.common.PageResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SportRecordServiceImpl implements SportRecordService {
    @Autowired
    private SportRecordMapper sportRecordMapper;
    @Autowired
    private SportTypeMapper sportTypeMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PointsMapper pointsMapper;
    @Autowired
    private PointsRecordMapper pointsRecordMapper;
    @Autowired
    private LevelRuleMapper levelRuleMapper;

    @Override
    @Transactional
    public int insert(SportRecord record) {
        // 获取运动类型信息
        SportType sportType = sportTypeMapper.selectById(record.getSportTypeId());
        if (sportType != null) {
            record.setSportTypeName(sportType.getName());
            // 计算卡路里
            if (record.getCalories() == null) {
                record.setCalories(record.getDuration() * sportType.getCaloriesPerMinute());
            }
            // 计算积分（根据运动类型配置的每分钟积分）
            int pointsPerMinute = sportType.getPointsPerMinute() != null ? sportType.getPointsPerMinute() : 1;
            record.setPoints(record.getDuration() * pointsPerMinute);
        }
        
        record.setCheckinTime(new Date());
        record.setCreateTime(new Date());
        
        int result = sportRecordMapper.insert(record);
        
        // 更新用户积分
        if (result > 0 && record.getPoints() != null) {
            User user = userMapper.selectById(record.getUserId());
            if (user != null) {
                // 处理用户积分为null的情况
                int currentPoints = user.getPoints() != null ? user.getPoints() : 0;
                int newPoints = currentPoints + record.getPoints();
                userMapper.updatePoints(record.getUserId(), newPoints);
                
                // 更新积分排行榜
                Points points = pointsMapper.selectByUserId(record.getUserId());
                if (points != null) {
                    points.setPoints(newPoints);
                    // 处理今日积分为null的情况
                    int todayPoints = points.getTodayPoints() != null ? points.getTodayPoints() : 0;
                    points.setTodayPoints(todayPoints + record.getPoints());
                    // 更新等级
                    LevelRule levelRule = levelRuleMapper.selectByPoints(newPoints);
                    points.setLevel(levelRule != null ? levelRule.getLevel() : 1);
                    pointsMapper.update(points);
                } else {
                    points = new Points();
                    points.setUserId(record.getUserId());
                    points.setUsername(user.getUsername());
                    points.setPoints(newPoints);
                    points.setTodayPoints(record.getPoints());
                    points.setWeekPoints(0);
                    points.setMonthPoints(0);
                    // 根据积分获取等级
                    LevelRule levelRule = levelRuleMapper.selectByPoints(newPoints);
                    points.setLevel(levelRule != null ? levelRule.getLevel() : 1);
                    pointsMapper.insert(points);
                }
                
                // 记录积分变化
                PointsRecord pointsRecord = new PointsRecord();
                pointsRecord.setUserId(record.getUserId());
                pointsRecord.setPoints(record.getPoints());
                pointsRecord.setType("sport");
                pointsRecord.setDescription("运动打卡获得积分");
                pointsRecord.setCreateTime(new Date());
                pointsRecordMapper.insert(pointsRecord);
            }
        }
        
        return result;
    }

    @Override
    public List<SportRecord> selectByUserId(Long userId, Date startDate, Date endDate) {
        return sportRecordMapper.selectByUserId(userId, startDate, endDate);
    }

    @Override
    public PageResult selectAll(Integer page, Integer size, Long userId, Date startDate, Date endDate) {
        PageHelper.startPage(page, size);
        List<SportRecord> list = sportRecordMapper.selectAll(userId, startDate, endDate);
        PageInfo<SportRecord> pageInfo = new PageInfo<>(list);
        return new PageResult(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public SportRecord selectById(Long id) {
        return sportRecordMapper.selectById(id);
    }

    @Override
    public int deleteById(Long id) {
        return sportRecordMapper.deleteById(id);
    }

    @Override
    public List<Map<String, Object>> getWeeklyStats(Long userId) {
        return sportRecordMapper.selectWeeklyStats(userId);
    }

    @Override
    public List<Map<String, Object>> getMonthlyStats(Long userId) {
        return sportRecordMapper.selectMonthlyStats(userId);
    }

    @Override
    public Map<String, Object> getTodayStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        Integer duration = sportRecordMapper.selectTodayTotalDuration(userId);
        Integer calories = sportRecordMapper.selectTodayTotalCalories(userId);
        stats.put("duration", duration != null ? duration : 0);
        stats.put("calories", calories != null ? calories : 0);
        return stats;
    }

    private Integer calculateLevel(Integer points) {
        if (points == null) return 1;
        LevelRule levelRule = levelRuleMapper.selectByPoints(points);
        return levelRule != null ? levelRule.getLevel() : 1;
    }
}

