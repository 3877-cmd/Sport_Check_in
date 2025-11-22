package com.sport.controller;

import com.sport.common.Result;
import com.sport.entity.LevelRule;
import com.sport.service.LevelRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/level-rule")
public class LevelRuleController {
    
    @Autowired
    private LevelRuleService levelRuleService;
    
    @GetMapping("/list")
    public Result list() {
        List<LevelRule> list = levelRuleService.selectAll();
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        LevelRule levelRule = levelRuleService.selectById(id);
        return Result.success(levelRule);
    }
    
    @GetMapping("/by-points/{points}")
    public Result getByPoints(@PathVariable Integer points) {
        LevelRule levelRule = levelRuleService.selectByPoints(points);
        return Result.success(levelRule);
    }
    
    @PostMapping
    public Result save(@RequestBody LevelRule levelRule) {
        int result = levelRuleService.insert(levelRule);
        return result > 0 ? Result.success() : Result.error("保存失败");
    }
    
    @PutMapping
    public Result update(@RequestBody LevelRule levelRule) {
        int result = levelRuleService.update(levelRule);
        return result > 0 ? Result.success() : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = levelRuleService.deleteById(id);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }
}

