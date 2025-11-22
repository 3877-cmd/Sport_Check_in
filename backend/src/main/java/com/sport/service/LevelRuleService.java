package com.sport.service;

import com.sport.entity.LevelRule;
import java.util.List;

public interface LevelRuleService {
    List<LevelRule> selectAll();
    LevelRule selectById(Long id);
    LevelRule selectByPoints(Integer points);
    int insert(LevelRule levelRule);
    int update(LevelRule levelRule);
    int deleteById(Long id);
}

