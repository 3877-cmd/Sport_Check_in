package com.sport.mapper;

import com.sport.entity.LevelRule;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface LevelRuleMapper {
    List<LevelRule> selectAll();
    LevelRule selectById(Long id);
    LevelRule selectByLevel(Integer level);
    LevelRule selectByPoints(Integer points); // 根据积分获取对应等级
    int insert(LevelRule levelRule);
    int update(LevelRule levelRule);
    int deleteById(Long id);
}

