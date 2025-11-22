package com.sport.service.impl;

import com.sport.entity.SportType;
import com.sport.mapper.FriendMapper;
import com.sport.mapper.SportRecordMapper;
import com.sport.mapper.SportTypeMapper;
import com.sport.service.SportTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SportTypeServiceImpl implements SportTypeService {
    @Autowired
    private SportTypeMapper sportTypeMapper;
    
    @Autowired
    private FriendMapper friendMapper;
    
    @Autowired
    private SportRecordMapper sportRecordMapper;

    @Override
    public List<SportType> selectAll() {
        return sportTypeMapper.selectAll();
    }

    @Override
    public SportType selectById(Long id) {
        return sportTypeMapper.selectById(id);
    }

    @Override
    public int insert(SportType sportType) {
        sportType.setCreateTime(new Date());
        sportType.setUpdateTime(new Date());
        return sportTypeMapper.insert(sportType);
    }

    @Override
    public int update(SportType sportType) {
        sportType.setUpdateTime(new Date());
        return sportTypeMapper.update(sportType);
    }

    @Override
    public int deleteById(Long id) {
        return sportTypeMapper.deleteById(id);
    }

    @Override
    public List<SportType> recommend(Long userId) {
        // 获取所有启用的运动类型
        List<SportType> allSportTypes = sportTypeMapper.selectAll().stream()
                .filter(st -> st.getStatus() != null && st.getStatus() == 1)
                .collect(Collectors.toList());
        
        if (allSportTypes.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 1. 获取用户的好友列表（已接受的好友）
        List<com.sport.entity.Friend> friends = friendMapper.selectByUserId(userId, 1);
        List<Long> friendIds = friends.stream()
                .map(f -> f.getFriendId())
                .collect(Collectors.toList());
        
        // 2. 获取用户自己的运动记录统计
        List<Map<String, Object>> userSportCounts = sportRecordMapper.selectSportTypeCountByUserIds(
                Collections.singletonList(userId));
        final Set<Long> userSportTypeIds;
        if (userSportCounts != null && !userSportCounts.isEmpty()) {
            userSportTypeIds = userSportCounts.stream()
                    .filter(m -> m.get("sport_type_id") != null)
                    .map(m -> ((Number) m.get("sport_type_id")).longValue())
                    .collect(Collectors.toSet());
        } else {
            userSportTypeIds = new HashSet<>();
        }
        
        // 3. 协同过滤：基于好友的运动偏好
        Map<Long, Integer> sportTypeScores = new HashMap<>();
        
        if (!friendIds.isEmpty()) {
            // 获取好友的运动记录统计
            List<Map<String, Object>> friendSportCounts = sportRecordMapper.selectSportTypeCountByUserIds(friendIds);
            
            // 计算每个运动类型的推荐分数（基于好友的打卡次数）
            if (friendSportCounts != null && !friendSportCounts.isEmpty()) {
                for (Map<String, Object> count : friendSportCounts) {
                    if (count.get("sport_type_id") != null) {
                        Long sportTypeId = ((Number) count.get("sport_type_id")).longValue();
                        Integer countValue = count.get("count") != null ? 
                                ((Number) count.get("count")).intValue() : 0;
                        
                        // 如果用户还没有这个运动类型的记录，增加推荐分数
                        if (!userSportTypeIds.contains(sportTypeId)) {
                            sportTypeScores.put(sportTypeId, sportTypeScores.getOrDefault(sportTypeId, 0) + countValue);
                        }
                    }
                }
            }
        }
        
        // 4. 如果基于好友的推荐不足3个，使用系统热门运动类型补充
        if (sportTypeScores.size() < 3) {
            List<Map<String, Object>> popularSports = sportRecordMapper.selectPopularSportTypes(10);
            
            if (popularSports != null && !popularSports.isEmpty()) {
                for (Map<String, Object> popular : popularSports) {
                    if (popular.get("sport_type_id") != null) {
                        Long sportTypeId = ((Number) popular.get("sport_type_id")).longValue();
                        Integer countValue = popular.get("count") != null ? 
                                ((Number) popular.get("count")).intValue() : 0;
                        
                        // 如果用户还没有这个运动类型，且推荐列表不足3个，添加进去
                        if (!userSportTypeIds.contains(sportTypeId) && sportTypeScores.size() < 3) {
                            // 如果已经存在，增加分数；否则添加
                            if (!sportTypeScores.containsKey(sportTypeId)) {
                                sportTypeScores.put(sportTypeId, countValue);
                            }
                        }
                    }
                }
            }
        }
        
        // 5. 如果还是不足3个，从所有运动类型中随机选择
        if (sportTypeScores.size() < 3) {
            List<SportType> availableTypes = allSportTypes.stream()
                    .filter(st -> !userSportTypeIds.contains(st.getId()))
                    .collect(Collectors.toList());
            
            Collections.shuffle(availableTypes);
            int needCount = 3 - sportTypeScores.size();
            for (int i = 0; i < Math.min(needCount, availableTypes.size()); i++) {
                SportType st = availableTypes.get(i);
                if (!sportTypeScores.containsKey(st.getId())) {
                    sportTypeScores.put(st.getId(), 0);
                }
            }
        }
        
        // 6. 按分数排序，取前3个
        List<Long> recommendedIds = sportTypeScores.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(3)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 7. 获取对应的运动类型对象
        List<SportType> recommended = new ArrayList<>();
        for (Long id : recommendedIds) {
            SportType st = allSportTypes.stream()
                    .filter(t -> t.getId().equals(id))
                    .findFirst()
                    .orElse(null);
            if (st != null) {
                recommended.add(st);
            }
        }
        
        // 确保返回3个（如果不足，从所有类型中补充）
        if (recommended.size() < 3) {
            List<SportType> remaining = allSportTypes.stream()
                    .filter(st -> !recommendedIds.contains(st.getId()))
                    .limit(3 - recommended.size())
                    .collect(Collectors.toList());
            recommended.addAll(remaining);
        }
        
        return recommended.stream().limit(3).collect(Collectors.toList());
    }
}

