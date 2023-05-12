package com.yang.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.yang.dto.Result;
import com.yang.entity.Shop;
import com.yang.mapper.ShopMapper;
import com.yang.service.IShopService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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



    @Override
    public Result queryShopById(Long id) {
        //1.拿到店铺id拼接key
        String shopKey = CACHE_SHOP_KEY + id;

        //2.查询redis
        String shopJson = stringRedisTemplate.opsForValue().get(shopKey);

        //3.缓存命中，直接返回
        if (StrUtil.isNotBlank(shopJson)){
            Shop shop = BeanUtil.toBean(shopJson, Shop.class);
            return Result.ok(shop);
        }
        //4.没命中，查询数据库
        Shop shop = getById(id);

        //5.数据库为空，返回错误信息，并且写入到redis
        if (shop == null){
            stringRedisTemplate.opsForValue().set(shopKey,"",CACHE_NULL_TTL,TimeUnit.MINUTES);
            return Result.fail("店铺不存在");
        }

        //6.命中数据库，写入redis，并且返回
        stringRedisTemplate.opsForValue().set(shopKey,JSONUtil.toJsonStr(shop),CACHE_SHOP_TTL,TimeUnit.MINUTES);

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