package com.yang.service.impl;



import cn.hutool.core.util.StrUtil;
import com.yang.domain.dto.Result;
import com.yang.domain.entity.Shop;
import com.yang.enums.AppHttpCodeEnum;
import com.yang.mapper.ShopMapper;
import com.yang.service.IShopService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.utils.CacheClient;
import com.yang.utils.SimpleRedisLock;
import com.yang.Constants.SystemConstants;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResult;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.domain.geo.GeoReference;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.yang.Constants.RabbitMqConstants.SHOP_EDIT_KEY;
import static com.yang.Constants.RabbitMqConstants.SHOP_TOPIC;
import static com.yang.Constants.RedisConstants.*;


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
    @Resource
    private ShopMapper shopMapper;
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private RabbitTemplate rabbitTemplate;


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
            return Result.fail(AppHttpCodeEnum.SHOP_NULL);
        }

        return Result.ok(shop);
    }

    /**
     * 使用自定义的互斥锁的方案解决
     */
    @Override
    public Result updateShop(Shop shop) {

        if (shop == null){
            return Result.fail(AppHttpCodeEnum.SHOP_NULL_EXIT);
        }
        Long id = shop.getId();

        //1.获取互斥锁
        SimpleRedisLock simpleRedisLock = new SimpleRedisLock(id.toString(),stringRedisTemplate);

        boolean lock = simpleRedisLock.tryLock(1000L);

        //2.如果获取互斥锁失败
        if (!lock){
            Result.fail(AppHttpCodeEnum.SHOP_IS_EDIT);
        }

        try {
            //3.先进行数据库修改
            updateById(shop);

            //4.再删除缓存
            stringRedisTemplate.delete(CACHE_SHOP_KEY + id);

            //5.返回修改结果
            return Result.ok();

        }
        finally {
            //6.释放锁
            simpleRedisLock.unlock();
        }
    }

    /**
     * 通过redisson实现的互斥锁
     */
    public Result updateShopByRedisson(Shop shop){

        if (shop == null){
            return Result.fail(AppHttpCodeEnum.SHOP_NULL_EXIT);
        }
        Long shopId = shop.getId();

        //1.创建锁对象
        RLock lock = redissonClient.getLock(LOCK_SHOP_KEY + shopId);

        //2.获取锁
        lock.lock(2,TimeUnit.SECONDS);

        try {
            //3.先进行数据库修改
            updateById(shop);

            //4.再删除缓存
            stringRedisTemplate.delete(CACHE_SHOP_KEY + shopId);

            //5.返回修改结果
            return Result.ok();
        }finally {

            lock.unlock();
        }

    }

    public Result updateMq(Shop shop){
        if (shop == null){
            return Result.fail(AppHttpCodeEnum.SHOP_NULL_EXIT);
        }
        Long shopId = shop.getId();
        //修改消息
        updateById(shop);
        //发送消息
        rabbitTemplate.convertAndSend(SHOP_TOPIC,SHOP_EDIT_KEY,shop.getId());

        return Result.ok();
    }


    /**
     * 基于Redis的GEO实现的附近店铺功能
     * @param typeId 商品类型
     * @param current 页码号
     * @param x 经度
     * @param y 维度
     * @return 符合要求的商户信息
     */
    @Override
    public Result queryShopByType(Integer typeId, Integer current, Double x, Double y) {

        // 1.判断是否需要根据坐标查询
        if (x == null || y == null) {
            // 2.不需要坐标查询，按数据库查询
            List<Shop> shopList = shopMapper.findAllShopByType(typeId,current,SystemConstants.DEFAULT_PAGE_SIZE);
            // 3.返回数据
            return Result.ok(shopList);
        }

        // 2.计算分页参数
        int from = (current - 1) * SystemConstants.DEFAULT_PAGE_SIZE;
        int end = current * SystemConstants.DEFAULT_PAGE_SIZE;

        // 3.查询redis、按照距离排序、分页。结果：shopId、distance
        String key = SHOP_GEO_KEY + typeId;

        // GEOSEARCH key BYLONLAT x y BYRADIUS 10 WITHDISTANCE
        GeoResults<RedisGeoCommands.GeoLocation<String>> results = stringRedisTemplate.opsForGeo()
                .search(
                        key,
                        GeoReference.fromCoordinate(x, y),
                        new Distance(5000),
                        RedisGeoCommands.GeoSearchCommandArgs.newGeoSearchArgs().includeDistance().limit(end)
                );
        // 4.解析出id
        if (results == null) {
            return Result.ok(Collections.emptyList());
        }
        List<GeoResult<RedisGeoCommands.GeoLocation<String>>> list = results.getContent();
        if (list.size() <= from) {
            // 没有下一页了，结束
            return Result.ok(Collections.emptyList());
        }
        // 4.1.截取 from ~ end的部分
        List<Long> ids = new ArrayList<>(list.size());
        Map<String, Distance> distanceMap = new HashMap<>(list.size());
        list.stream().skip(from).forEach(result -> {
            // 4.2.获取店铺id
            String shopIdStr = result.getContent().getName();
            ids.add(Long.valueOf(shopIdStr));
            // 4.3.获取距离
            Distance distance = result.getDistance();
            distanceMap.put(shopIdStr, distance);
        });

        // 5.根据id查询Shop
        String idStr = StrUtil.join(",", ids);

        List<Shop> shops = query().in("id", ids).last("ORDER BY FIELD(id," + idStr + ")").list();

        for (Shop shop : shops) {
            shop.setDistance(distanceMap.get(shop.getId().toString()).getValue());
        }
        // 6.返回
        return Result.ok(shops);
    }
}
