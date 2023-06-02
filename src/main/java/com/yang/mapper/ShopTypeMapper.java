package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.domian.entity.ShopType;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
public interface ShopTypeMapper extends BaseMapper<ShopType> {

    /**
     * 查询所有的店铺类型
     * @return 店铺类型集合
     */
    List<ShopType> findAllShopType();
}
