package com.yang.service;

import com.yang.domain.dto.Result;
import com.yang.domain.entity.Voucher;
import com.baomidou.mybatisplus.extension.service.IService;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
public interface IVoucherService extends IService<Voucher> {
    /**
     * 查询店铺里的优惠券信息
     * @param shopId 店铺
     * @return 优惠券信息
     */
    Result queryVoucherOfShop(Long shopId);

    /**
     * 新增秒杀优惠券信息
     * @param voucher 优惠券信息
     */
    void addSeckillVoucher(Voucher voucher);
}
