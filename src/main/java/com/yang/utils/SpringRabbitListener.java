package com.yang.utils;

import cn.hutool.json.JSONUtil;
import com.yang.entity.VoucherOrder;
import com.yang.mapper.SeckillVoucherMapper;
import com.yang.service.ISeckillVoucherService;
import com.yang.service.IVoucherOrderService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  消息队列监听器
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
@Component
@Slf4j
public class SpringRabbitListener {

    @Resource
    private RedissonClient redissonClient;
    @Resource
    private IVoucherOrderService voucherOrderServiceImpl2;
    @Resource
    private SeckillVoucherMapper seckillVoucherMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;


    @RabbitListener(queues = "simple.queue")
    public void createVoucherOrder(VoucherOrder voucherOrder) throws InterruptedException {
        System.out.println("消息队列开始执行");
        Long userId = voucherOrder.getUserId();
        Long voucherId = voucherOrder.getVoucherId();
        // 创建分布式锁对象
        RLock redisLock = redissonClient.getLock("lock:order:" + userId);
        // 尝试获取锁
        boolean isLock = redisLock.tryLock();
        // 判断
        if (!isLock) {
            // 获取分布式锁对象失败
            log.error("不允许重复下单！");
            return;
        }
        try {
            // 5.1.查询订单
            int count = voucherOrderServiceImpl2.query().eq("user_id", userId).eq("voucher_id", voucherId).count();
            // 5.2.判断是否存在
            if (count > 0) {
                // 用户已经购买过了
                log.error("不允许重复下单！");
                return;
            }
            // 6.扣减库存-1
            boolean success = seckillVoucherMapper.updateStock(voucherId);

            if (!success) {
                // 扣减失败
                log.error("库存不足！");
                return;
            }
            // 7.创建订单
            voucherOrderServiceImpl2.save(voucherOrder);
        } finally {
            // 释放锁
            redisLock.unlock();
        }
    }

    @RabbitListener(queues = "work.queue")
    public void refreshCache(String key, Object value, Long ttl, TimeUnit unit){
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(value),ttl,unit);
    }

}
