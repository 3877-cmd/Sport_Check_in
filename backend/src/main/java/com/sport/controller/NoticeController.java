package com.sport.controller;

import com.sport.common.Result;
import com.sport.common.PageResult;
import com.sport.entity.Notice;
import com.sport.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {
    @Autowired
    private NoticeService noticeService;

    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) String title) {
        PageResult pageResult = noticeService.selectPage(page, size, title);
        return Result.success(pageResult);
    }

    @GetMapping("/enabled")
    public Result getEnabled() {
        List<Notice> list = noticeService.selectEnabled();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        Notice notice = noticeService.selectById(id);
        return Result.success(notice);
    }

    @PostMapping
    public Result save(@RequestBody Notice notice) {
        int result = noticeService.insert(notice);
        return result > 0 ? Result.success() : Result.error("保存失败");
    }

    @PutMapping
    public Result update(@RequestBody Notice notice) {
        int result = noticeService.update(notice);
        return result > 0 ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = noticeService.deleteById(id);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }
}

