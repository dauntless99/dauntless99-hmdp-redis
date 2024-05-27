package com.yang;


import com.yang.config.RedisBloomFilter;
import com.yang.domain.entity.Blog;
import com.yang.domain.entity.Shop;
import com.yang.domain.entity.Voucher;
import com.yang.mapper.BlogMapper;
import com.yang.mapper.VoucherMapper;
import com.yang.service.IShopService;
import com.yang.service.IVoucherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.yang.constants.RedisConstants.SHOP_GEO_KEY;


@SpringBootTest
public class YangApplicationTest {
    @Resource
    private BlogMapper blogMapper;
    @Resource
    private IShopService shopService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private RedisTemplate<String,Integer> redisTemplate;
    @Resource
    private VoucherMapper voucherMapper;
    @Resource
    private IVoucherService voucherService;
    @Autowired
    private RedisBloomFilter<Long> redisBloomFilter;


    @Test
    public void add(){
        Voucher voucher = new Voucher();
        voucher.setId(2L);
        voucher.setShopId(2L);
        voucher.setTitle("200元代金券");
        voucher.setSubTitle("周一至周五均可使用");
        voucher.setRules("全场通用\\n无需预约\\n可无限叠加\\不兑现、不找零\\n仅限堂食");
        voucher.setPayValue(10000L);
        voucher.setActualValue(20000L);
        voucher.setType(1);
        voucher.setStatus(1);
        voucher.setStock(null);
        voucher.setBeginTime(LocalDateTime.now());
        voucher.setStock(100);
        voucher.setEndTime(LocalDateTime.now().plusYears(10L));

        voucherService.addSeckillVoucher(voucher);
    }

    @Test
    public void select(){
        List<Voucher> vouchers = voucherMapper.selectList(null);

        for (Voucher voucher:vouchers) {
            System.out.println(voucher);
        }
    }

    @Test
    public void testSimpleQueue() {
        List<Blog> blogs = blogMapper.queryBlogPages(1, 2L, 5);

        blogs.forEach(System.out::println);

    }
    @Test
    public void test(){
        for (int i = 0; i < 10; i++) {
            SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
            String date = format.format(new Date());
            String key = "PO"+date;
            Integer num = redisTemplate.opsForValue().get(key);
            if (num == null) {
                redisTemplate.opsForValue().set(key,1,1, TimeUnit.DAYS);
                num = redisTemplate.opsForValue().get(key);
            }
            String res = String.format("%04d", num);
            String result = key + res;
            redisTemplate.opsForValue().increment(key);
            System.out.println(result);
        }

    }

    @Test
    void loadShopData() {
        // 1.查询店铺信息
        List<Shop> list = shopService.list();
        // 2.把店铺分组，按照typeId分组，typeId一致的放到一个集合
        Map<Long, List<Shop>> map = list.stream().collect(Collectors.groupingBy(Shop::getTypeId));
        // 3.分批完成写入Redis
        for (Map.Entry<Long, List<Shop>> entry : map.entrySet()) {
            // 3.1.获取类型id
            Long typeId = entry.getKey();
            String key = SHOP_GEO_KEY + typeId;
            // 3.2.获取同类型的店铺的集合
            List<Shop> value = entry.getValue();
            List<RedisGeoCommands.GeoLocation<String>> locations = new ArrayList<>(value.size());
            // 3.3.写入redis GEOADD key 经度 纬度 member
            for (Shop shop : value) {
                locations.add(new RedisGeoCommands.GeoLocation<>(
                        shop.getId().toString(),
                        new Point(shop.getX(), shop.getY())
                ));
            }
            stringRedisTemplate.opsForGeo().add(key, locations);
        }
    }

    @Test
    public void get() {

        System.out.println(redisBloomFilter.exist(14L));

        System.out.println(redisBloomFilter.exist(15L));

    }
}
