package com.sport.controller;

import com.sport.common.Result;
import com.sport.common.PageResult;
import com.sport.entity.CommunityPost;
import com.sport.service.CommunityPostService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/community-post")
public class CommunityPostController {
    
    @Autowired
    private CommunityPostService communityPostService;
    
    @GetMapping("/list")
    public Result list(@RequestParam(required = false) Long userId,
                      @RequestParam(required = false) Integer visibility,
                      @RequestParam(required = false) String startDate,
                      @RequestParam(required = false) String endDate,
                      @RequestParam(required = false) Long currentUserId) {
        try {
            Date start = startDate != null ? new SimpleDateFormat("yyyy-MM-dd").parse(startDate) : null;
            Date end = endDate != null ? new SimpleDateFormat("yyyy-MM-dd").parse(endDate) : null;
            List<CommunityPost> list = communityPostService.selectAll(userId, visibility, start, end, currentUserId);
            return Result.success(list);
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                      @RequestParam(defaultValue = "10") Integer size,
                      @RequestParam(required = false) Long userId,
                      @RequestParam(required = false) Integer visibility,
                      @RequestParam(required = false) Long currentUserId) {
        try {
            PageHelper.startPage(page, size);
            List<CommunityPost> list = communityPostService.selectAll(userId, visibility, null, null, currentUserId);
            PageInfo<CommunityPost> pageInfo = new PageInfo<>(list);
            return Result.success(new PageResult(pageInfo.getTotal(), pageInfo.getList()));
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id, @RequestParam(required = false) Long currentUserId) {
        CommunityPost post = communityPostService.selectById(id, currentUserId);
        if (post != null) {
            return Result.success(post);
        }
        return Result.error("帖子不存在或无权限查看");
    }
    
    @PostMapping
    public Result save(@RequestBody CommunityPost post) {
        int result = communityPostService.insert(post);
        return result > 0 ? Result.success() : Result.error("发布失败");
    }
    
    @PutMapping
    public Result update(@RequestBody CommunityPost post) {
        int result = communityPostService.update(post);
        return result > 0 ? Result.success() : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = communityPostService.deleteById(id);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }
    
    @PostMapping("/{id}/like")
    public Result toggleLike(@PathVariable Long id, @RequestParam Long userId) {
        boolean isLiked = communityPostService.toggleLike(id, userId);
        return Result.success(isLiked);
    }
}

