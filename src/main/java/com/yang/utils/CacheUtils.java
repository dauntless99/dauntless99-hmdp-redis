package com.yang.utils;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.yang.dto.RedisData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static com.yang.utils.RedisConstants.CACHE_NULL_TTL;
import static com.yang.utils.RedisConstants.LOCK_SHOP_KEY;

/**
 * 缓存工具类
 * @author Admin
 */
@Slf4j
@Component
public class CacheUtils {

    private final StringRedisTemplate stringRedisTemplate;

    private static final ExecutorService CACHE_REBUILD_EXECUTOR = Executors.newFixedThreadPool(10);

    public CacheUtils(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    //写入redis并且设置过期时间
    public void set(String key, Object value, Long time, TimeUnit unit){

        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(value),time,unit);
    }
    //写入redis并设置罗技过期时间
    public void setWithLogicalExpire(String key, Object value, Long time, TimeUnit unit){
        //将传递过来的数据封装成RedisData对象
        RedisData redisData = new RedisData();
        //设置值
        redisData.setData(value);
        //设置逻辑过期数据时间：当前时间+传递过来的时间转化为秒 = 到期时间
        redisData.setExpireTime(LocalDateTime.now().plusSeconds(unit.toSeconds(time)));
        //写入redis
        stringRedisTemplate.opsForValue().set(key,JSONUtil.toJsonStr(redisData));
    }

    /**
     * 缓存空值解决缓存穿透
     * @param keyPrefix key的前缀
     * @param id 进行查询的条件
     * @param type 返回值类型
     * @param dbFallback 操作逻辑函数
     * @param time 时间
     * @param unit 时间单位
     * @param <R> 返回值泛型
     * @param <ID> 泛型
     * @return 泛型
     */
    public <R,ID> R queryWithPassThrough
            (String keyPrefix, ID id, Class<R> type, Function<ID,R> dbFallback,Long time,TimeUnit unit){
        //0.拼接key
        String key = keyPrefix + id;
        //1.从redis里面拿到缓存
        String json = stringRedisTemplate.opsForValue().get(key);

        //2.拿到缓存，直接返回
        if (StrUtil.isNotBlank(json)){
            return JSONUtil.toBean(json,type);
        }
        //3.不存在，根据id执行函数
        R r = dbFallback.apply(id);

        //4.查询失败，将空值写入到redis并设置过期时间，返回null
        if (r == null){
            stringRedisTemplate.opsForValue().set(key,"",CACHE_NULL_TTL,TimeUnit.MINUTES);
            return null;
        }
        //5.查询成功，将信息写入到redis，返回
        this.set(key,r,time,unit);
        return r;
    }

    /**
     * 通过布隆过滤器解决缓存穿透
     * @param keyPrefix key的前缀
     * @param id 进行查询的条件
     * @param type 返回值类型
     * @param dbFallback 操作逻辑函数
     * @param time 时间
     * @param unit 时间单位
     * @param <R> 返回值泛型
     * @param <ID> 泛型
     * @return 泛型
     */
    public <R,ID> R queryWithBloomFilterUtil
        (String keyPrefix, ID id, Class<R> type, Function<ID,R> dbFallback,Long time,TimeUnit unit){
        //TODO 功能未完成
        return null;
    }

    /**
     * 逻辑过期解决缓存击穿问题
     * 优点：线程不阻塞，性能好
     * 缺点：一致性较差，额外内存消耗
     * @param keyPrefix key的前缀
     * @param id 进行查询的条件
     * @param type 返回值类型
     * @param dbFallback 操作逻辑函数
     * @param time 时间
     * @param unit 时间单位
     * @param <R> 返回值泛型
     * @param <ID> 泛型
     * @return 泛型
     */
    public <R, ID> R queryWithLogicalExpire
            (String keyPrefix, ID id, Class<R> type, Function<ID,R> dbFallback,Long time,TimeUnit unit){
        //1.拼接key
        String key = keyPrefix + id;

        //2.查询redis
        String json = stringRedisTemplate.opsForValue().get(key);

        //3.缓存未命中,说明，没有这个数据,或者redis出现错误
        if (StrUtil.isBlank(json)){
            return null;
        }

        //4.命中，将json反序列化->RedisData->R,同时拿到过期时间
        RedisData redisData = JSONUtil.toBean(json, RedisData.class);
        R r = JSONUtil.toBean((JSONObject) redisData.getData(), type);
        LocalDateTime expireTime = redisData.getExpireTime();

        //5.判断是否过期
        if (expireTime.isAfter(LocalDateTime.now())){
            //过期时间在当前时间之后,未过期
            return r;
        }

        //6.已经过期，尝试获取互斥锁
        String lockKey = LOCK_SHOP_KEY + id;
        boolean isLock = tryLock(lockKey);

        //7.获取锁成功，开启独立线程，进行缓存重建
        if (isLock){
            try {
                CACHE_REBUILD_EXECUTOR.submit(()->{
                    R newR = dbFallback.apply(id);
                    //缓存重建
                    this.setWithLogicalExpire(key,newR,time,unit);
                });
            }catch (Exception e){
                throw new RuntimeException(e);
            }finally {
                //释放锁
                unlock(lockKey);
            }
        }
        //8.返回新旧数据
        return r;
    }

    /**
     * 互斥锁解决缓存击穿问题
     * 优点：实现简单，一致性好，没有额外的内存消耗
     * 缺点：死锁风险，线程需要阻塞，性能较差
     * @param keyPrefix key的前缀
     * @param id 进行查询的条件
     * @param type 返回值类型
     * @param dbFallback 操作逻辑函数
     * @param time 时间
     * @param unit 时间单位
     * @param <R> 返回值泛型
     * @param <ID> 泛型
     * @return 泛型
     */
    public <R, ID> R queryWithMutex(
            String keyPrefix, ID id, Class<R> type, Function<ID, R> dbFallback, Long time, TimeUnit unit){
        //1.拼接key
        String key = keyPrefix + id;

        //2.查询redis缓存
        String json = stringRedisTemplate.opsForValue().get(key);

        //3.命中缓存，直接返回
        if (StrUtil.isNotBlank(json)){
            return JSONUtil.toBean(json,type);
        }

        //4.未命中，尝试获取锁，进行缓存重建
        String lockKey = LOCK_SHOP_KEY + id;
        R r = null;
        try {
            boolean isLock = tryLock(lockKey);
            //5.获取失败，休眠一段时间后重试
            if (!isLock){
                Thread.sleep(50);
                return queryWithMutex(keyPrefix, id, type, dbFallback, time, unit);
            }
            //6.获取成功，根据id查询数据库
            r = dbFallback.apply(id);

            //7.数据库不存在，写入空值到redis
            if (r == null){
                // 将空值写入redis
                stringRedisTemplate.opsForValue().set(key, "", CACHE_NULL_TTL, TimeUnit.MINUTES);
                // 返回错误信息
                return null;
            }
            //8.数据库存在，写入redis并且返回
            this.set(key, r, time, unit);

        } catch (InterruptedException e) {
            e.printStackTrace();
        }finally {
            //9.释放锁
            unlock(key);
        }
        //10.返回数据
        return r;
    }
    private boolean tryLock(String key) {
        Boolean flag = stringRedisTemplate.opsForValue().setIfAbsent(key, "1", 10, TimeUnit.SECONDS);
        return BooleanUtil.isTrue(flag);
    }

    private void unlock(String key) {
        stringRedisTemplate.delete(key);
    }

}
