//package com.yang.lock.config;
//
//import lombok.Data;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//
///**
// * <p>
// * 锁的配置信息
// * </p>
// * @author yang
// * @date 2023/7/13
// */
//@ConfigurationProperties(prefix = LockConfig.PREFIX)
//@Data
//public class LockConfig {
//
//    public static final String PREFIX = "yang.lock";
//    /**
//     * redisson地址
//     */
//    private String address;
//    /**
//     * redis密码
//     */
//    private String password;
//    /**
//     * 数据库使用
//     */
//    private int database=15;
//    /**
//     * 默认阻塞时间
//     */
//    private long waitTime = 5;
//    /**
//     * 锁超时释放时间
//     */
//    private long leaseTime = 30;
//
//
//}
