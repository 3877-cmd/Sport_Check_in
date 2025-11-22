package com.sport.controller;

import com.sport.common.Result;
import com.sport.common.PageResult;
import com.sport.entity.User;
import com.sport.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;
    
    @Autowired
    private CaptchaController captchaController;

    @PostMapping("/login")
    public Result login(@RequestParam String username, 
                       @RequestParam String password,
                       @RequestParam(required = false) String captchaId,
                       @RequestParam(required = false) String captchaCode) {
        // 验证验证码
        if (captchaId == null || captchaCode == null || !captchaController.verifyCaptcha(captchaId, captchaCode)) {
            return Result.error("验证码错误或已过期");
        }
        
        User user = userService.login(username, password);
        if (user != null) {
            return Result.success(user);
        }
        return Result.error("用户名或密码错误");
    }

    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestParam(required = false) String username,
                       @RequestParam(required = false) String nickname) {
        PageResult pageResult = userService.selectPage(page, size, username, nickname);
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        User user = userService.selectById(id);
        return Result.success(user);
    }

    @PostMapping
    public Result save(@RequestBody User user) {
        int result = userService.insert(user);
        return result > 0 ? Result.success() : Result.error("保存失败");
    }

    @PutMapping
    public Result update(@RequestBody User user) {
        try {
            int result = userService.update(user);
            return result > 0 ? Result.success() : Result.error("更新失败");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = userService.deleteById(id);
        return result > 0 ? Result.success() : Result.error("删除失败");
    }
}

