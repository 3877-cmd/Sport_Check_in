package com.sport.controller;

import com.sport.common.Result;
import com.sport.entity.SportType;
import com.sport.service.SportTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/sport-type")
public class SportTypeController {
    @Autowired
    private SportTypeService sportTypeService;

    @GetMapping("/list")
    public Result list() {
        List<SportType> list = sportTypeService.selectAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        SportType sportType = sportTypeService.selectById(id);
        return Result.success(sportType);
    }

    @PostMapping
    public Result save(@RequestBody SportType sportType) {
        int result = sportTypeService.insert(sportType);
        return result > 0 ? Result.success() : Result.error("保存失败");
    }

    @PutMapping
    public Result update(@RequestBody SportType sportType) {
        int result = sportTypeService.update(sportType);
        return result > 0 ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = sportTypeService.deleteById(id);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }

    @GetMapping("/recommend")
    public Result recommend(@RequestParam Long userId) {
        List<SportType> recommended = sportTypeService.recommend(userId);
        return Result.success(recommended);
    }
}

