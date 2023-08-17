package com.yang.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LikeTypeEnum {

    /**
     * 点赞
     */
    LIKE("点赞","1","1"),


    UNLIKE("未点赞","0","-1");


    /**
     * 点赞类型
     */
    private final String msg;

    /**
     * 点赞状态
     */
    private final String code;

    /**
     * 点赞数值
     */
    private final String data;
}
