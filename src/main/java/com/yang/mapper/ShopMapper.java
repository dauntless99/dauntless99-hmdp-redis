package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.domain.entity.Shop;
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
public interface ShopMapper extends BaseMapper<Shop> {
    /**
     * 根据id查询店铺信息
     * @param id 店铺id
     * @return
     */
    Shop selectShopById(@Param("id") Long id);

    /**
     * 根据类型查询店铺数据
     * @param typeId 店铺类型id
     * @param current current
     * @param pageSize pageSize
     * @return 店铺数据集合
     */
    List<Shop> findAllShopByType(@Param("typeId") Integer typeId, @Param("current") Integer current, @Param("pageSize") int pageSize);
}
