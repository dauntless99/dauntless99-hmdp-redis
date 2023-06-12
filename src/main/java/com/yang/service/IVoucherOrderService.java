//package com.yang.service;
//
//import com.yang.domain.dto.Result;
//import com.yang.domain.entity.VoucherOrder;
//import com.baomidou.mybatisplus.extension.service.IService;
//
//
///**
// * <p>
// *  服务实现类
// * </p>
// *
// * @author yang
// * @since 2022-10-22
// */
//public interface IVoucherOrderService extends IService<VoucherOrder> {
//    /**
//     * 通过乐观锁解决超卖问题
//     * 通过悲观苏解决一人一单问题
//     * 通过redis解决分布式问题
//     * 通过redisson解决redis实现的分布式锁的缺陷
//     * 通过异步开辟线程的方式实现异步下单
//     * @param voucherId 优惠券id
//     * @return 抢购结果
//     */
//    Result seckillVoucher(Long voucherId);
//}
