package com.yang.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * <p>
 * redisson配置文件
 * </p>
 * @author yang
 * @date 2023/6/25
 */
@Configuration
public class RedissonConfig {
    @Value(value = "${spring.redis.host}")
    private String host;
    @Value(value = "${spring.redis.port}")
    private String port;
    @Value(value = "${spring.redis.password}")
    private String password;

    @Bean
    public RedissonClient redissonClient(){
        // 配置
        Config config = new Config();
        config.useSingleServer().setAddress("redis://"+host+":"+port);
        // 仅当密码非空时才设置密码（避免无密码Redis报 AUTH 错误）
        if (password != null && !password.isEmpty()) {
            config.useSingleServer().setPassword(password);
        }
        // 创建RedissonClient对象
        return Redisson.create(config);
    }
}
