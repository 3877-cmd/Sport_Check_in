package com.sport.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class RedisConfig {
    // Spring Boot 2.x 已经自动配置了 StringRedisTemplate
    // 无需手动创建 Bean，直接使用自动配置即可
}

