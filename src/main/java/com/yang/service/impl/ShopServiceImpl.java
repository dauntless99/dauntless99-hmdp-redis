package com.yang.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.yang.dto.Result;
import com.yang.entity.Shop;
import com.yang.mapper.ShopMapper;
import com.yang.service.IShopService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.utils.CacheClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

import java.util.concurrent.TimeUnit;

import static com.yang.utils.RedisConstants.*;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author yang
 * @since 2022-12-22
 */
@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements IShopService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private CacheClient cacheClient;


    @Override
    public Result queryShopById(Long id) {

        //通过缓存空值的方式解决缓存穿透
        Shop shop = cacheClient.
                queryWithPassThrough(CACHE_SHOP_KEY,id,Shop.class,this::getById,CACHE_SHOP_TTL,TimeUnit.MINUTES);

        /*
        通过互斥锁方式来解决缓存击穿
        Shop shop = cacheClient.
                queryWithMutex(CACHE_SHOP_KEY,id,Shop.class,this::getById,CACHE_SHOP_TTL,TimeUnit.MINUTES);

        通过逻辑过期的方式解决缓存击穿
        Shop shop = cacheClient.
                queryWithLogicalExpire(CACHE_SHOP_KEY,id,Shop.class,this::getById,CACHE_SHOP_TTL,TimeUnit.MINUTES);

         */
        if (shop == null){
            return Result.fail("店铺不存在");
        }

        return Result.ok(shop);
    }


    @Override
    @Transactional
    public Result updateShop(Shop shop) {
        Long id = shop.getId();
        //安全性判断
        if (id == null){
            return Result.fail("店铺id不能为空");
        }
        //先更新数据库
        updateById(shop);
        //后删除缓存
        stringRedisTemplate.delete(CACHE_SHOP_KEY + id);

        return Result.ok();
    }
}
//    @Override
//    public Result queryShopById(Long id) {
//        //1.从redis查询商铺数据
//        String key = CACHE_SHOP_KEY + id;
//
//        //2.判断是否命中，命中直接返回
//        String shopJson = stringRedisTemplate.opsForValue().get(key);
//
//        if (StrUtil.isNotBlank(shopJson)){
//            Shop shop = JSONUtil.toBean(shopJson, Shop.class);
//            return Result.ok(shop);
//        }
//
//        //3.不存在，查询数据库
//        Shop shop = getById(id);
//
//        //4.数据库不存在，返回错误信息
//        if (shop == null){
//            return Result.fail("店铺数据不存在！");
//        }
//
//        //5，存在，返回并且写入redis
//        stringRedisTemplate.opsForValue().set(key,JSONUtil.toJsonStr(shop),30L, TimeUnit.MINUTES);
//
//        return Result.ok(shop);
//    }