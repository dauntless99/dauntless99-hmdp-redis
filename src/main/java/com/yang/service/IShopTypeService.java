package com.yang.service;

import com.yang.domain.dto.Result;
import com.yang.domain.entity.ShopType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
public interface IShopTypeService extends IService<ShopType> {
    /**
     * 查找所有的店铺类型数据
     * @return 店铺类型集合
     */
    List<ShopType> queryTypeList();
}
