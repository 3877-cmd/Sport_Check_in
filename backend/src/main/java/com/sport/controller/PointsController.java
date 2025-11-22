package com.sport.controller;

import com.sport.common.Result;
import com.sport.entity.Points;
import com.sport.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/points")
public class PointsController {
    @Autowired
    private PointsService pointsService;

    @GetMapping("/ranking")
    public Result getRanking(@RequestParam(required = false, defaultValue = "100") Integer limit) {
        List<Points> list = pointsService.getRankingList(limit);
        return Result.success(list);
    }

    @GetMapping("/user/{userId}")
    public Result getByUserId(@PathVariable Long userId) {
        Points points = pointsService.getByUserId(userId);
        return Result.success(points);
    }
}

