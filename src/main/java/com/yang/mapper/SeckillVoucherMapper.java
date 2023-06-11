package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.domain.entity.SeckillVoucher;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
public interface SeckillVoucherMapper extends BaseMapper<SeckillVoucher> {
    /**
     * 修改秒杀优惠券的库存(当库存量>0时)
     * @param voucherId 秒杀优惠券id
     * @return 修改结果
     */
    boolean updateStock(@Param("voucherId") Long voucherId);
}
