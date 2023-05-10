package com.yang.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用于设置逻辑过期数据
 */
@Data
public class RedisData {
    private LocalDateTime expireTime;
    private Object data;
}
