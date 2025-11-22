package com.sport.controller;

import com.sport.common.Result;
import com.sport.common.PageResult;
import com.sport.entity.Banner;
import com.sport.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/banner")
public class BannerController {
    @Autowired
    private BannerService bannerService;

    @GetMapping("/list")
    public Result list(@RequestParam(required = false) String title) {
        List<Banner> list = bannerService.selectAll(title);
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) String title) {
        PageResult pageResult = bannerService.selectPage(page, size, title);
        return Result.success(pageResult);
    }

    @GetMapping("/enabled")
    public Result getEnabled() {
        List<Banner> list = bannerService.selectEnabled();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        Banner banner = bannerService.selectById(id);
        return Result.success(banner);
    }

    @PostMapping
    public Result save(@RequestBody Banner banner) {
        int result = bannerService.insert(banner);
        return result > 0 ? Result.success() : Result.error("保存失败");
    }

    @PutMapping
    public Result update(@RequestBody Banner banner) {
        int result = bannerService.update(banner);
        return result > 0 ? Result.success() : Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = bannerService.deleteById(id);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }
}

