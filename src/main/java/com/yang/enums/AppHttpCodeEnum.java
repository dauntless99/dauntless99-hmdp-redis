package com.yang.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <p>
 * 自定义返回信息枚举类
 * </p>
 * @author yang
 * @date 2023/5/29
 */
@Getter
@AllArgsConstructor
public enum AppHttpCodeEnum {
    /**
     * 博客不存在
     */
    BLOG_NULL("博客不存在"),

    USER_NO_LOGIN("用户还没有登录"),

    ADD_BLOG_LOSER( "新增笔记失败"),

    NULL_USER_LIKE("暂时还没有用户点赞"),

    SHOP_NULL("店铺不存在"),

    SHOP_NULL_EXIT("店铺不能为空"),

    SHOP_IS_EDIT("店铺正在修改中，请稍后重试"),

    COED_ERROR("验证码已过期或验证码输入错误"),

    ACCESS_LIMIT_REACHED("访问高峰期，请稍等！"),

    PHONE_CHECK_ERROR("手机号格式错误");

    final String msg;
}