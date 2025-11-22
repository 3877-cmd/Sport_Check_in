package com.sport.service.impl;

import com.sport.entity.Challenge;
import com.sport.mapper.ChallengeMapper;
import com.sport.mapper.UserMapper;
import com.sport.mapper.SportTypeMapper;
import com.sport.mapper.PointsMapper;
import com.sport.mapper.PointsRecordMapper;
import com.sport.mapper.LevelRuleMapper;
import com.sport.service.ChallengeService;
import com.sport.entity.User;
import com.sport.entity.SportType;
import com.sport.entity.Points;
import com.sport.entity.PointsRecord;
import com.sport.entity.LevelRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

@Service
public class ChallengeServiceImpl implements ChallengeService {
    @Autowired
    private ChallengeMapper challengeMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private SportTypeMapper sportTypeMapper;
    @Autowired
    private PointsMapper pointsMapper;
    @Autowired
    private PointsRecordMapper pointsRecordMapper;
    @Autowired
    private LevelRuleMapper levelRuleMapper;

    @Override
    @Transactional
    public int insert(Challenge challenge) {
        User initiator = userMapper.selectById(challenge.getInitiatorId());
        User receiver = userMapper.selectById(challenge.getReceiverId());
        SportType sportType = sportTypeMapper.selectById(challenge.getSportTypeId());
        
        if (initiator != null) {
            challenge.setInitiatorName(initiator.getNickname());
        }
        if (receiver != null) {
            challenge.setReceiverName(receiver.getNickname());
        }
        if (sportType != null) {
            challenge.setSportTypeName(sportType.getName());
        }
        
        challenge.setStatus(0); // 待接受
        challenge.setCreateTime(new Date());
        challenge.setStartTime(new Date());
        
        return challengeMapper.insert(challenge);
    }

    @Override
    @Transactional
    public int acceptChallenge(Long id) {
        Challenge challenge = challengeMapper.selectById(id);
        if (challenge != null && challenge.getStatus() == 0) {
            challenge.setStatus(1); // 进行中
            return challengeMapper.update(challenge);
        }
        return 0;
    }

    @Override
    @Transactional
    public int completeChallenge(Long id, Long userId, Integer duration) {
        Challenge challenge = challengeMapper.selectById(id);
        if (challenge == null) {
            return 0;
        }
        
        if (challenge.getInitiatorId().equals(userId)) {
            challenge.setInitiatorDuration(duration);
        } else if (challenge.getReceiverId().equals(userId)) {
            challenge.setReceiverDuration(duration);
        }
        
        // 检查是否双方都完成了
        if (challenge.getInitiatorDuration() != null && challenge.getReceiverDuration() != null) {
            challenge.setStatus(2); // 已完成
            challenge.setEndTime(new Date());
            
            // 给双方奖励积分
            int rewardPoints = 50; // 挑战完成奖励50积分
            updateChallengePoints(challenge.getInitiatorId(), rewardPoints);
            updateChallengePoints(challenge.getReceiverId(), rewardPoints);
        }
        
        return challengeMapper.update(challenge);
    }

    private void updateChallengePoints(Long userId, Integer points) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            // 处理用户积分为null的情况
            int currentPoints = user.getPoints() != null ? user.getPoints() : 0;
            int newPoints = currentPoints + points;
            userMapper.updatePoints(userId, newPoints);
            
            Points pointsEntity = pointsMapper.selectByUserId(userId);
            if (pointsEntity != null) {
                pointsEntity.setPoints(newPoints);
                // 更新等级
                LevelRule levelRule = levelRuleMapper.selectByPoints(newPoints);
                pointsEntity.setLevel(levelRule != null ? levelRule.getLevel() : 1);
                pointsMapper.update(pointsEntity);
            } else {
                // 如果积分排行榜不存在，创建新记录
                pointsEntity = new Points();
                pointsEntity.setUserId(userId);
                pointsEntity.setUsername(user.getUsername());
                pointsEntity.setPoints(newPoints);
                pointsEntity.setTodayPoints(0);
                pointsEntity.setWeekPoints(0);
                pointsEntity.setMonthPoints(0);
                // 根据积分获取等级
                LevelRule levelRule = levelRuleMapper.selectByPoints(newPoints);
                pointsEntity.setLevel(levelRule != null ? levelRule.getLevel() : 1);
                pointsMapper.insert(pointsEntity);
            }
            
            PointsRecord record = new PointsRecord();
            record.setUserId(userId);
            record.setPoints(points);
            record.setType("challenge");
            record.setDescription("挑战完成获得积分");
            record.setCreateTime(new Date());
            pointsRecordMapper.insert(record);
        }
    }

    private Integer calculateLevel(Integer points) {
        if (points == null) return 1;
        LevelRule levelRule = levelRuleMapper.selectByPoints(points);
        return levelRule != null ? levelRule.getLevel() : 1;
    }

    @Override
    public List<Challenge> selectByUserId(Long userId) {
        return challengeMapper.selectByUserId(userId);
    }

    @Override
    public Challenge selectById(Long id) {
        return challengeMapper.selectById(id);
    }

    @Override
    public int update(Challenge challenge) {
        return challengeMapper.update(challenge);
    }

    @Override
    public int deleteById(Long id) {
        return challengeMapper.deleteById(id);
    }
}

