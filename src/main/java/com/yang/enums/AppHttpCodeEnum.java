package com.yang.enums;

/**
 * <p>
 * 自定义返回信息枚举类
 * </p>
 * @author yang
 * @date 2023/5/29
 */
public enum AppHttpCodeEnum {
    /**
     * 博客不存在
     */
    BLOG_NULL("博客不存在"),

    ADD_BLOG_LOSER( "新增笔记失败"),

    NULL_USER_LIKE("暂时还没有用户点赞"),

    SHOP_NULL("店铺不存在"),

    SHOP_NULL_EXIT("店铺不能为空"),

    SHOP_IS_EDIT("店铺正在修改中，请稍后重试"),

    PHONE_ERROR("手机号格式错误"),

    COED_ERROR("验证码校验错误"),

    STOCK_NULL("库存不足"),

    ORDER_EXISTS("不能重复下单");

    final String msg;

    AppHttpCodeEnum( String errorMessage){
        this.msg = errorMessage;
    }

    public String getMsg() {
        return msg;
    }
}