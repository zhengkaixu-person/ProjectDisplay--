package com.zkxproject.project_display.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.zkxproject.project_display.common.Result;
import java.time.Duration;

@RestController
@RequestMapping("api/dev")
public class RedisDevController {
    @Autowired
    StringRedisTemplate stringRedisTemplate;

    @GetMapping("/redis")
    public Result<String> redis() {
        String key ="dev:redis:test";
        stringRedisTemplate.opsForValue().set(key, "连接成功", Duration.ofSeconds(60));

        String value = stringRedisTemplate.opsForValue().get(key);
        return Result.success(value);
    }
}
