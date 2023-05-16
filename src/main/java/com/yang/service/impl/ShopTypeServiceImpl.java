package com.yang.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.yang.dto.Result;
import com.yang.entity.ShopType;
import com.yang.mapper.ShopTypeMapper;
import com.yang.service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.utils.CacheClient;
import com.yang.utils.RedisConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.yang.utils.RedisConstants.CACHE_SHOP_TTL;
import static com.yang.utils.RedisConstants.CACHE_TYPE_LIST;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ShopTypeMapper shopTypeMapper;
    @Resource
    private CacheClient cacheClient;

    @Override
    public Result queryTypeList() {
        //1.从redis中查询类型缓存
        String typeJson = stringRedisTemplate.opsForValue().get(CACHE_TYPE_LIST);

        //2.如果缓存不为空，直接返回
        if (StrUtil.isNotBlank(typeJson)) {
            List<ShopType> shopTypeList = JSONUtil.toList(typeJson, ShopType.class);
            return Result.ok(shopTypeList);
        }
        //3.为空，查询数据库
        List<ShopType> shopTypeList = shopTypeMapper.findAllShopType();

        //4.将数据库信息保存到缓存
        cacheClient.set(CACHE_TYPE_LIST,shopTypeList,CACHE_SHOP_TTL,TimeUnit.MINUTES);

        return Result.ok(shopTypeList);
    }
}
