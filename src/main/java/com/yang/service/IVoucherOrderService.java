package com.yang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yang.domain.dto.Result;
import com.yang.domain.entity.VoucherOrder;
/**
 * <p>
 * 秒杀结果
 * </p>
 * @author yang
 * @date 2023/8/15
 */
public interface IVoucherOrderService extends IService<VoucherOrder> {

    /**
     * 优惠券秒杀
     * @param voucherId 优惠券id
     * @return 秒杀结果
     */
    Long seckillVoucher(Long voucherId);

}