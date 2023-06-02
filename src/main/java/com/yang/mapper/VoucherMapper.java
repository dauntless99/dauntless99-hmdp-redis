package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.domian.entity.Voucher;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
public interface VoucherMapper extends BaseMapper<Voucher> {
    /**
     * 根据id查询所有优惠券
     * @param shopId 店铺id
     * @return 优惠券或者秒杀优惠券
     */
    List<Voucher> queryVoucherOfShop(@Param("shopId") Long shopId);
}
