package com.yang.domian.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用于封装逻辑过期数据
 * @author yang
 * @since 2022-10-22
 */
@Data
public class RedisData {
    private LocalDateTime expireTime;
    private Object data;
}
