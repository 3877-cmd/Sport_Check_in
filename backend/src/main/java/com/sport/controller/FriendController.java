package com.sport.controller;

import com.sport.common.Result;
import com.sport.entity.Friend;
import com.sport.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/friend")
public class FriendController {
    
    @Autowired
    private FriendService friendService;
    
    @GetMapping("/list")
    public Result list(@RequestParam Long userId, @RequestParam(required = false) Integer status) {
        List<Friend> list = friendService.selectByUserId(userId, status);
        return Result.success(list);
    }
    
    @GetMapping("/requests")
    public Result getFriendRequests(@RequestParam Long userId) {
        List<Friend> list = friendService.selectFriendRequests(userId);
        return Result.success(list);
    }
    
    @PostMapping("/add")
    public Result addFriend(@RequestParam Long userId, @RequestParam Long friendId) {
        int result = friendService.addFriend(userId, friendId);
        return result > 0 ? Result.success() : Result.error("添加失败，可能已经是好友");
    }
    
    @PostMapping("/accept")
    public Result acceptFriend(@RequestParam Long userId, @RequestParam Long friendId) {
        int result = friendService.acceptFriend(userId, friendId);
        return result > 0 ? Result.success() : Result.error("接受失败");
    }
    
    @PostMapping("/reject")
    public Result rejectFriend(@RequestParam Long userId, @RequestParam Long friendId) {
        int result = friendService.rejectFriend(userId, friendId);
        return result > 0 ? Result.success() : Result.error("拒绝失败");
    }
    
    @DeleteMapping
    public Result deleteFriend(@RequestParam Long userId, @RequestParam Long friendId) {
        int result = friendService.deleteFriend(userId, friendId);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }
}

