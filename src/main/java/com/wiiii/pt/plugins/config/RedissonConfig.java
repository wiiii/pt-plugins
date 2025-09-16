package com.wiiii.pt.plugins.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {

    @Value("${redisson.single-server-config.address}")
    private String address;

    @Value("${redisson.single-server-config.database}")
    private int database;

    @Value("${redisson.threads}")
    private int threads;

    @Value("${redisson.netty-threads}")
    private int nettyThreads;

    @Value("${redisson.codec.class}")
    private String codecClass;

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useSingleServer()
                .setAddress(address)
                .setDatabase(database);

//        if (StringUtils.isNotBlank(password)) {
//            config.useSingleServer().setPassword(password);
//        }
        config.setThreads(threads);
        config.setNettyThreads(nettyThreads);
        try {
            config.setCodec((org.redisson.client.codec.Codec) Class.forName(codecClass).getDeclaredConstructor().newInstance());
        } catch (Exception e) {
            throw new RuntimeException("Failed to set codec", e);
        }
        return Redisson.create(config);
    }
}
