package com.sport.service.impl;

import com.sport.entity.LevelRule;
import com.sport.mapper.LevelRuleMapper;
import com.sport.service.LevelRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LevelRuleServiceImpl implements LevelRuleService {
    
    @Autowired
    private LevelRuleMapper levelRuleMapper;
    
    @Override
    public List<LevelRule> selectAll() {
        return levelRuleMapper.selectAll();
    }
    
    @Override
    public LevelRule selectById(Long id) {
        return levelRuleMapper.selectById(id);
    }
    
    @Override
    public LevelRule selectByPoints(Integer points) {
        return levelRuleMapper.selectByPoints(points);
    }
    
    @Override
    public int insert(LevelRule levelRule) {
        return levelRuleMapper.insert(levelRule);
    }
    
    @Override
    public int update(LevelRule levelRule) {
        return levelRuleMapper.update(levelRule);
    }
    
    @Override
    public int deleteById(Long id) {
        return levelRuleMapper.deleteById(id);
    }
}

