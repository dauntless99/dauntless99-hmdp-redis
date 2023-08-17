package com.yang.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <p>
 * 缓存一致性枚举
 * </p>
 * @author yang
 * @date 2023/6/15
 */
@Getter
@AllArgsConstructor
public enum ConsistentTypeEnum {

    /**
     * 强一致性方案
     */
    STRONG("强一致性","strongConsistentImpl"),

    /**
     * 最终一致性方案
     */
    FINAL("最终一致性","finalConsistentImpl");

    /**
     * 点赞类型
     */
    private final String consistentType;

    /**
     * 策略
     */
    private final String strategy;
}
