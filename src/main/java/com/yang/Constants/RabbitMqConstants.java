package com.yang.Constants;

/**
 * <p>
 *  RabbitMq系统常量
 * </p>
 * @author yang
 * @date 2023/6/12
 */
public class RabbitMqConstants {

    /**
     * 创建订单队列
     */
    public static final String ORDER_QUEUE = "order.queue";
    /**
     * 订单队列
     */
    public static final String SHOP_TOPIC = "shop.topic";
    /**
     * 新增和修改店铺队列
     */
    public static final String EDIT_SHOP_QUEUE = "edit.shop.queue";
    /**
     * 删除店铺队列
     */
    public static final String DELETE_SHOP_QUEUE = "delete.order.queue";
    /**
     * 新增和修改的RoutingKey
     */
    public static final String SHOP_EDIT_KEY = "shop.edit.key";
    /**
     * 删除的RoutingKey
     */
    public static final String SHOP_DELETE_KEY = "shop.delete.key";


}
