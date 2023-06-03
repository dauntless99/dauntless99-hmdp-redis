package com.yang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yang.domian.dto.Result;
import com.yang.domian.entity.VoucherOrder;

public interface IVoucherOrderServiceMq extends IService<VoucherOrder> {
    /**
     * 通过乐观锁解决超卖问题
     * 通过悲观苏解决一人一单问题
     * 通过redis解决分布式问题
     * 通过redisson解决redis实现的分布式锁的缺陷
     * 通过异步MQ监听机制的方式实现异步下单
     * @param voucherId 优惠券id
     * @return 抢购结果
     */
    Result seckillVoucher(Long voucherId);

}