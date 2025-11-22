package com.sport.controller;

import com.sport.common.Result;
import com.sport.common.PageResult;
import com.sport.entity.News;
import com.sport.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/news")
public class NewsController {
    @Autowired
    private NewsService newsService;

    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) String title) {
        PageResult pageResult = newsService.selectPage(page, size, title);
        return Result.success(pageResult);
    }

    @GetMapping("/enabled")
    public Result getEnabled() {
        List<News> list = newsService.selectEnabled();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        News news = newsService.selectById(id);
        newsService.increaseViews(id);
        return Result.success(news);
    }

    @PostMapping
    public Result save(@RequestBody News news) {
        int result = newsService.insert(news);
        return result > 0 ? Result.success() : Result.error("保存失败");
    }

    @PutMapping
    public Result update(@RequestBody News news) {
        int result = newsService.update(news);
        return result > 0 ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = newsService.deleteById(id);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }
}

