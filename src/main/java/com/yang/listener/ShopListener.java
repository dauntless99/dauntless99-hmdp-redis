package com.yang.listener;


import com.yang.Constants.RabbitMqConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static com.yang.Constants.RedisConstants.CACHE_SHOP_KEY;

@Component
@Slf4j
public class ShopListener {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @RabbitListener(queues = RabbitMqConstants.EDIT_SHOP_QUEUE)
    public void listenShopEdit(Long shopId){
        stringRedisTemplate.delete(CACHE_SHOP_KEY + shopId);
    }
}
