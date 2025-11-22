package com.sport.controller;

import com.sport.common.Result;
import com.sport.entity.Challenge;
import com.sport.service.ChallengeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/challenge")
public class ChallengeController {
    @Autowired
    private ChallengeService challengeService;

    @PostMapping("/create")
    public Result create(@RequestBody Challenge challenge) {
        int result = challengeService.insert(challenge);
        return result > 0 ? Result.success() : Result.error("创建挑战失败");
    }

    @GetMapping("/list")
    public Result list(@RequestParam Long userId) {
        List<Challenge> list = challengeService.selectByUserId(userId);
        return Result.success(list);
    }

    @PostMapping("/accept/{id}")
    public Result accept(@PathVariable Long id) {
        int result = challengeService.acceptChallenge(id);
        return result > 0 ? Result.success() : Result.error("接受挑战失败");
    }

    @PostMapping("/complete")
    public Result complete(@RequestParam Long id, @RequestParam Long userId, @RequestParam Integer duration) {
        int result = challengeService.completeChallenge(id, userId, duration);
        return result > 0 ? Result.success() : Result.error("完成挑战失败");
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        Challenge challenge = challengeService.selectById(id);
        return Result.success(challenge);
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = challengeService.deleteById(id);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }
}

