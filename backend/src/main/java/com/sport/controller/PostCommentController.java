package com.sport.controller;

import com.sport.common.Result;
import com.sport.entity.PostComment;
import com.sport.service.PostCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/post-comment")
public class PostCommentController {
    
    @Autowired
    private PostCommentService postCommentService;
    
    @GetMapping("/post/{postId}")
    public Result getByPostId(@PathVariable Long postId) {
        List<PostComment> list = postCommentService.selectByPostId(postId);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        PostComment comment = postCommentService.selectById(id);
        return Result.success(comment);
    }
    
    @PostMapping
    public Result save(@RequestBody PostComment comment) {
        int result = postCommentService.insert(comment);
        return result > 0 ? Result.success() : Result.error("评论失败");
    }
    
    @PutMapping
    public Result update(@RequestBody PostComment comment) {
        int result = postCommentService.update(comment);
        return result > 0 ? Result.success() : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = postCommentService.deleteById(id);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }
}

