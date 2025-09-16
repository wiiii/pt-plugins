package com.wiiii.pt.plugins.common.runner;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  系统初始化操作 加载热数据
 * </p>
 *
 * @author Dope
 * @since 2025-03-03
 */
@Slf4j
@Component
@AllArgsConstructor
public class InitRunner implements CommandLineRunner {

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public void run(String... args) {
        // 加载服务配置
        try {
            String testKey = "startTest";
            stringRedisTemplate.opsForValue().set(testKey, "success");
            stringRedisTemplate.expire(testKey, 1L, TimeUnit.MINUTES);
            log.info("Started test successfully");
            log.info("Loading hot data successfully");
        } catch (RedisConnectionFailureException e) {
            log.error("Error starting test", e);
        }
    }
}
