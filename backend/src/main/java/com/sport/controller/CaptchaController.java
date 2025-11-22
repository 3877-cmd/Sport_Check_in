package com.sport.controller;

import com.sport.common.Result;
import com.sport.utils.CaptchaUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/captcha")
public class CaptchaController {
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final int CAPTCHA_EXPIRE_MINUTES = 5;
    
    @GetMapping("/generate")
    public Result generateCaptcha() {
        // 生成验证码
        CaptchaUtil.CaptchaResult captchaResult = CaptchaUtil.generateCaptcha();
        
        // 生成唯一标识
        String captchaId = UUID.randomUUID().toString().replace("-", "");
        
        // 存储到Redis，5分钟过期
        redisTemplate.opsForValue().set(
            CAPTCHA_PREFIX + captchaId,
            captchaResult.getCode(),
            CAPTCHA_EXPIRE_MINUTES,
            TimeUnit.MINUTES
        );
        
        return Result.success(new CaptchaResponse(captchaId, captchaResult.getImage()));
    }
    
    /**
     * 验证验证码（供其他Controller调用）
     */
    public boolean verifyCaptcha(String captchaId, String code) {
        if (captchaId == null || code == null) {
            return false;
        }
        
        String storedCode = redisTemplate.opsForValue().get(CAPTCHA_PREFIX + captchaId);
        if (storedCode == null) {
            return false;
        }
        
        // 验证后删除
        redisTemplate.delete(CAPTCHA_PREFIX + captchaId);
        
        return storedCode.equalsIgnoreCase(code);
    }
    
    private static class CaptchaResponse {
        private String captchaId;
        private String image;
        
        public CaptchaResponse(String captchaId, String image) {
            this.captchaId = captchaId;
            this.image = image;
        }
        
        public String getCaptchaId() {
            return captchaId;
        }
        
        public String getImage() {
            return image;
        }
    }
}

