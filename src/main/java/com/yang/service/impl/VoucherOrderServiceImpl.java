package com.yang.service.impl;

import com.yang.dto.Result;
import com.yang.entity.SeckillVoucher;
import com.yang.entity.VoucherOrder;
import com.yang.mapper.SeckillVoucherMapper;
import com.yang.mapper.VoucherOrderMapper;
import com.yang.service.ISeckillVoucherService;
import com.yang.service.IVoucherOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.service.IVoucherService;
import com.yang.utils.RedisIdWorker;
import com.yang.utils.UserHolder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class VoucherOrderServiceImpl extends ServiceImpl<VoucherOrderMapper, VoucherOrder> implements IVoucherOrderService {

    @Resource
    private ISeckillVoucherService seckillVoucherService;
    @Resource
    private SeckillVoucherMapper seckillVoucherMapper;
    @Resource
    private RedisIdWorker redisIdWorker;

    @Override
    public Result seckillVoucher(Long voucherId) {
        //1.根据订单查询优惠券信息
        SeckillVoucher voucher = seckillVoucherService.getById(voucherId);

        //2.判断秒杀是否开始或者结束
        if (voucher.getBeginTime().isAfter(LocalDateTime.now())){
            //秒杀未开始
            return Result.fail("秒杀未开始");
        }
        if (voucher.getEndTime().isBefore(LocalDateTime.now())){
            //秒杀已经结束
            return Result.fail("秒杀已经结束");
        }

        //4.开始，判断库存是否充足

        Integer stock = voucher.getStock();
        //5.库存不充足，返回
        if (stock <= 0){
            return Result.fail("库存不足");
        }

        //6.库存充足，扣减库存
        boolean success = seckillVoucherMapper.updateStock(voucherId);

        if (!success) {
            //扣减库存
            return Result.fail("库存不足！");
        }

        //7.创建订单信息
        VoucherOrder voucherOrder = new VoucherOrder();

        //8.补充订单信息
        //8.1 订单信息
        long orderId = redisIdWorker.nextId("order");
        voucherOrder.setId(orderId);

        //8.2 用户信息
        Long userId = UserHolder.getUser().getId();
        voucherOrder.setUserId(userId);

        voucherOrder.setVoucherId(voucherId);

        save(voucherOrder);

        //8.返回订单信息
        return Result.ok(orderId);
    }
}
