package com.sport.controller;

import com.sport.common.Result;
import com.sport.entity.SportRecord;
import com.sport.service.SportRecordService;
import com.sport.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/sport-record")
public class SportRecordController {
    @Autowired
    private SportRecordService sportRecordService;

    @PostMapping("/checkin")
    public Result checkin(@RequestBody SportRecord record) {
        int result = sportRecordService.insert(record);
        return result > 0 ? Result.success() : Result.error("打卡失败");
    }

    @GetMapping("/list")
    public Result list(@RequestParam(required = false) Long userId,
                       @RequestParam(required = false) String startDate,
                       @RequestParam(required = false) String endDate) {
        try {
            Date start = startDate != null ? new SimpleDateFormat("yyyy-MM-dd").parse(startDate) : null;
            Date end = endDate != null ? new SimpleDateFormat("yyyy-MM-dd").parse(endDate) : null;
            List<SportRecord> list = sportRecordService.selectByUserId(userId, start, end);
            // 格式化时间
            list.forEach(record -> {
                if (record.getCheckinTime() != null) {
                    record.setCheckinTime(record.getCheckinTime());
                }
            });
            return Result.success(list);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) Long userId,
                       @RequestParam(required = false) String startDate,
                       @RequestParam(required = false) String endDate) {
        try {
            Date start = startDate != null ? new SimpleDateFormat("yyyy-MM-dd").parse(startDate) : null;
            Date end = endDate != null ? new SimpleDateFormat("yyyy-MM-dd").parse(endDate) : null;
            com.sport.common.PageResult pageResult = sportRecordService.selectAll(page, size, userId != null ? userId : null, start, end);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/today")
    public Result getTodayStats(@RequestParam Long userId) {
        Map<String, Object> stats = sportRecordService.getTodayStats(userId);
        return Result.success(stats);
    }

    @GetMapping("/weekly")
    public Result getWeeklyStats(@RequestParam Long userId) {
        List<Map<String, Object>> stats = sportRecordService.getWeeklyStats(userId);
        return Result.success(stats);
    }

    @GetMapping("/monthly")
    public Result getMonthlyStats(@RequestParam Long userId) {
        List<Map<String, Object>> stats = sportRecordService.getMonthlyStats(userId);
        return Result.success(stats);
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = sportRecordService.deleteById(id);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }
}

