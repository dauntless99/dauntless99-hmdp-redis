package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.domian.entity.VoucherOrder;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
public interface VoucherOrderMapper extends BaseMapper<VoucherOrder> {
    /**
     * 根据优惠券id和用户id查询订单数量
     * @param voucherId 优惠券id
     * @param userId 用户id
     * @return 订单数量
     */
    int findVoucherOrder(@Param("voucherId") Long voucherId, @Param("userId") Long userId);
}
