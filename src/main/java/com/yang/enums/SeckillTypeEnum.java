package com.yang.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <p>
 * 秒杀状态枚举
 * </p>
 * @author yang
 * @date 2023/8/15
 */
@Getter
@AllArgsConstructor
public enum SeckillTypeEnum {

    /**
     * 不在秒杀时间段
     */
    NOT_SECKILL_TIME("不在秒杀时间段",0L),

    /**
     * 库存不足
     */
    STOCK_NULL("库存不足",1L),

    /**
     * 重复下单
     */
    REPEAT_ORDER("重复下单",2L),

    /**
     * 秒杀结束
     */
    SECKILL_ERROR("秒杀失败",3L);


    private final String mag;

    private final Long code;

}
