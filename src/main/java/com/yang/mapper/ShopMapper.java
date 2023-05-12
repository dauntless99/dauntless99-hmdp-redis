package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.entity.Shop;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author yang
 * @since 2021-12-22
 */
public interface ShopMapper extends BaseMapper<Shop> {
    Shop selectShopById(@Param("id") Long id);

    List<Shop> findAllShopByType(@Param("typeId") Integer typeId, @Param("current") Integer current, @Param("pageSize") int pageSize);
}
