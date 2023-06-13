package com.yang.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.domain.dto.Result;
import com.yang.domain.entity.VoucherOrder;
import com.yang.mapper.VoucherOrderMapper;
import com.yang.service.IVoucherOrderServiceMq;
import com.yang.utils.RedisIdWorker;
import com.yang.utils.UserHolder;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Objects;

import static com.yang.Constants.RabbitMqConstants.ORDER_QUEUE;
import static com.yang.enums.AppHttpCodeEnum.ORDER_EXISTS;
import static com.yang.enums.AppHttpCodeEnum.STOCK_NULL;


/**
 * <p>
 *  服务实现类，基于MQ来解决异步下问题
 * </p>
 *
 * @author yang
 * @since 2022-12-22
 */
@Service
public class VoucherOrderServiceImplMq extends ServiceImpl<VoucherOrderMapper, VoucherOrder> implements IVoucherOrderServiceMq {

    @Resource
    private RedisIdWorker redisIdWorker;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private RabbitTemplate rabbitTemplate;

    /**
     * lua脚本
     */
    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;
    //加载lua脚本
    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("seckill2.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
    }

    /**
     * 判断购买资格
     * @param voucherId 拿到抢到的优惠券id
     * @return 该用户是否有秒杀的资格
     */
    @Override
    public Result seckillVoucher(Long voucherId) {
        //1.拿到用户id
        Long userId = UserHolder.getUser().getId();
        //2.生成订单id
        long orderId = redisIdWorker.nextId("order");
        //3.执行lua脚本，判断用户是否具有秒杀资格，库存不足返回1，重复下单返回2，执行成功返回0
        Long result = stringRedisTemplate.execute(
                SECKILL_SCRIPT,
                //传递key参数集合，没有key，传递一个空集合
                Collections.emptyList(),
                voucherId.toString(), userId.toString(), String.valueOf(orderId)
        );
        //4.判断结果是否为0
        int flag = Objects.requireNonNull(result).intValue();

        if (flag != 0){
            return Result.fail(flag == 1 ? STOCK_NULL : ORDER_EXISTS);
        }
        //5.等于0，说明下单成功，封装数据
        VoucherOrder voucherOrder = new VoucherOrder();
        voucherOrder.setVoucherId(voucherId);
        voucherOrder.setUserId(userId);
        voucherOrder.setId(orderId);

        //6.将信息保存到rabbitMQ当中
        rabbitTemplate.convertAndSend(ORDER_QUEUE,voucherOrder);

        return Result.ok(orderId);
    }



/*  基于redisson的客户端实现的分布式锁，完成的超卖系统和一人一单问题

    缺点：整个代码串行执行，创建独立线程，实现异步下单
    @Override
    public Result seckillVoucher(Long voucherId) {
        // 1.查询优惠券
        SeckillVoucher voucher = seckillVoucherService.getById(voucherId);
        // 2.判断秒杀是否开始
        if (voucher.getBeginTime().isAfter(LocalDateTime.now())) {
            // 尚未开始
            return Result.fail("秒杀尚未开始！");
        }
        // 3.判断秒杀是否已经结束
        if (voucher.getEndTime().isBefore(LocalDateTime.now())) {
            // 尚未开始
            return Result.fail("秒杀已经结束！");
        }
        // 4.判断库存是否充足
        if (voucher.getStock() < 1) {
            // 库存不足
            return Result.fail("库存不足！");
        }
        Long userId = UserHolder.getUser().getId();
        //基于redisson实现的分布式锁
        RLock lock = redissonClient.getLock("lock:order:" + userId);
        //获取锁对象
        boolean isLock = lock.tryLock();
        //加锁失败
        if (!isLock) {
            return Result.fail("不允许重复下单");
        }
        try {
            //获取代理对象(事务)
            IVoucherOrderService proxy = (IVoucherOrderService) AopContext.currentProxy();
            return proxy.createVoucherOrder(voucherId,userId);
        } finally {
            //释放锁
            lock.unlock();
        }

    }

    @Override
    public Result createVoucherOrder(Long voucherId, Long userId) {
        //1.判断用户是否下过单
        int count = voucherOrderMapper.findVoucherOrder(voucherId,userId);

        //2.说明用户已经购买过了
        if (count > 0){
            return Result.fail("用户已经购买过一次！");
        }
        //3.没下过单，扣减库存-1
        boolean success = seckillVoucherService.updateStock(voucherId);
        //4.扣减失败，说明库存不足
        if (!success) {
            return Result.fail("库存不足！");
        }
        //5.扣减成功，创建订单
        VoucherOrder voucherOrder = new VoucherOrder();
        //5.1.订单id
        long orderId = redisIdWorker.nextId("order");
        voucherOrder.setId(orderId);
        //5.2.用户id
        voucherOrder.setUserId(userId);
        //5.3.代金券id
        voucherOrder.setVoucherId(voucherId);
        //5.4.新增订单
        save(voucherOrder);
        //6.返回订单id
        return Result.ok(orderId);
    }

 */

/*  基于redis的setnx的分布式锁，解决死锁，锁误删，原子性等操作
    存在问题：重入问题，不可重试，超时释放，主从一致性等四个问题
    @Override
    public Result seckillVoucher(Long voucherId) {

        //1.查询优惠券信息
        SeckillVoucher voucher = seckillVoucherService.getById(voucherId);

        //2.判断是否在秒杀时间段
        if (voucher.getBeginTime().isAfter(LocalDateTime.now())){
            return Result.fail("秒杀还没开始！");
        }
        if (voucher.getEndTime().isBefore(LocalDateTime.now())){
            return Result.fail("秒杀已经结束");
        }
        //3.秒杀开启，判断库存是否充足
        Integer stock = voucher.getStock();

        //4.不充足，返回库存不充足
        if (stock < 1){
            return Result.fail("库存不足");
        }

        //5.创建订单
        Long userId = UserHolder.getUser().getId();
        //创建锁对象(新增代码)
        SimpleRedisLock lock = new SimpleRedisLock("order:" + userId, stringRedisTemplate);
        //获取锁对象,时间为1200毫秒
        boolean isLock = lock.tryLock(1200);
        //加锁失败
        if (!isLock) {
            return Result.fail("不允许重复下单");
        }
        //6.添加锁，防止在事务提交之前锁被释放了
        synchronized (userId.toString().intern()){
            return voucherOrderService.createVoucherOrder(voucherId,userId);
        }
    }


    @Override
    public Result createVoucherOrder(Long voucherId, Long userId) {
        //1.判断用户是否下过单
        int count = voucherOrderMapper.findVoucherOrder(voucherId,userId);

        //2.说明用户已经购买过了
        if (count > 0){
            return Result.fail("用户已经购买过一次！");
        }
        //3.没下过单，扣减库存-1
        boolean success = seckillVoucherService.updateStock(voucherId);
        //4.扣减失败，说明库存不足
        if (!success) {
            return Result.fail("库存不足！");
        }
        //5.扣减成功，创建订单
        VoucherOrder voucherOrder = new VoucherOrder();
        //5.1.订单id
        long orderId = redisIdWorker.nextId("order");
        voucherOrder.setId(orderId);
        //5.2.用户id
        voucherOrder.setUserId(userId);
        //5.3.代金券id
        voucherOrder.setVoucherId(voucherId);
        //5.4.新增订单
        save(voucherOrder);
        //6.返回订单id
        return Result.ok(orderId);
    }
*/

/*
    单体模式下：解决的超卖问题和一人一单
    @Override
    public Result seckillVoucher(Long voucherId) {

        //1.查询优惠券信息
        SeckillVoucher voucher = seckillVoucherService.getById(voucherId);

        //2.判断是否在秒杀时间段
        if (voucher.getBeginTime().isAfter(LocalDateTime.now())){
            return Result.fail("秒杀还没开始！");
        }
        if (voucher.getEndTime().isBefore(LocalDateTime.now())){
            return Result.fail("秒杀已经结束");
        }

        //3.秒杀开启，判断库存是否充足
        Integer stock = voucher.getStock();

        //4.不充足，返回库存不充足
        if (stock < 1){
            return Result.fail("库存不足");
        }
        //5.创建订单
        Long userId = UserHolder.getUser().getId();
        //5.1.添加锁，防止在事务提交之前锁被释放了
        synchronized (userId.toString().intern()){
            return voucherOrderService.createVoucherOrder(voucherId,userId);
        }
    }

    @Override
    public Result createVoucherOrder(Long voucherId, Long userId) {
        //1.判断用户是否下过单
        int count = voucherOrderMapper.findVoucherOrder(voucherId,userId);

        //2.说明用户已经购买过了
        if (count > 0){
            return Result.fail("用户已经购买过一次！");
        }
        //3.没下过单，扣减库存-1
        boolean success = seckillVoucherService.updateStock(voucherId);
        //4.扣减失败，说明库存不足
        if (!success) {
            return Result.fail("库存不足！");
        }
        //5.扣减成功，创建订单
        VoucherOrder voucherOrder = new VoucherOrder();
        //5.1.订单id
        long orderId = redisIdWorker.nextId("order");
        voucherOrder.setId(orderId);
        //5.2.用户id
        voucherOrder.setUserId(userId);
        //5.3.代金券id
        voucherOrder.setVoucherId(voucherId);
        //5.4.新增订单
        save(voucherOrder);
        //6.返回订单id
        return Result.ok(orderId);
    }

 */
}
