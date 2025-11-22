package com.sport.service.impl;

import com.sport.entity.Points;
import com.sport.entity.User;
import com.sport.mapper.PointsMapper;
import com.sport.mapper.UserMapper;
import com.sport.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PointsServiceImpl implements PointsService {
    @Autowired
    private PointsMapper pointsMapper;
    
    @Autowired
    private UserMapper userMapper;

    @Override
    public List<Points> getRankingList(Integer limit) {
        List<Points> list = pointsMapper.selectRankingList(limit != null ? limit : 100);
        // 填充用户信息（头像、昵称）
        for (Points points : list) {
            if (points.getUserId() != null) {
                User user = userMapper.selectById(points.getUserId());
                if (user != null) {
                    points.setNickname(user.getNickname());
                    points.setAvatar(user.getAvatar());
                }
            }
        }
        return list;
    }

    @Override
    public Points getByUserId(Long userId) {
        return pointsMapper.selectByUserId(userId);
    }
}

