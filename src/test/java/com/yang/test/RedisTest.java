//package com.yang.test;
//
//
//
//import com.google.common.collect.Lists;
//import com.google.common.collect.Sets;
//import com.yang.domain.dto.UserDTO;
//import com.yang.domain.entity.Shop;
//import com.yang.domain.entity.UserBlog;
//import com.yang.job.FlushFollowDataJob;
//import com.yang.job.FlushLikeDataJob;
//import com.yang.mapper.FollowMapper;
//import com.yang.mapper.UserBlogMapper;
//import com.yang.mapper.UserMapper;
//import com.yang.service.IBlogService;
//import com.yang.service.IShopService;
//import com.yang.service.IVoucherOrderService;
//import com.yang.service.impl.VoucherOrderServiceImpl;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.data.geo.Point;
//import org.springframework.data.redis.connection.RedisGeoCommands;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import javax.annotation.Resource;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//import static com.yang.constants.RedisConstants.*;
//
//@SpringBootTest
//public class RedisTest {
//
//    @Resource
//    private StringRedisTemplate stringRedisTemplate;
//    @Resource
//    private IShopService shopService;
//    @Resource
//    private IBlogService blogService;
//    @Resource
//    private FlushLikeDataJob updateLikeCountJob;
//    @Resource
//    private FlushFollowDataJob flushFollowDataJob;
//    @Resource
//    private UserBlogMapper userBlogMapper;
//    @Resource
//    private FollowMapper followMapper;
//    @Resource
//    private FlushLikeDataJob flushLikeDataJob;
//    @Resource
//    private IVoucherOrderService voucherOrderServiceImpl;
//    private static final String PREFIX = BLOG_LIKED_KEY_MAP + "*";
//    @Test
//    void setUp() {
//        // flushLikeDataJob.flushLikeStatus2DB();
//
//        // blogService.likeBlog(24L);
//
//        // userBlogMapper.batchDelete(Lists.newArrayList(),"23");
//
//        Long orderId = voucherOrderServiceImpl.seckillVoucher(10L);
//
//        System.out.println(orderId);
//
//    }
//
//    @Test
//    void test() {
//
//    }
//    @Test
//    void loadShopData() {
//        // 1.查询店铺信息
//        List<Shop> list = shopService.list();
//        // 2.把店铺分组，按照typeId分组，typeId一致的放到一个集合
//        Map<Long, List<Shop>> map = list.stream().collect(Collectors.groupingBy(Shop::getTypeId));
//        // 3.分批完成写入Redis
//        for (Map.Entry<Long, List<Shop>> entry : map.entrySet()) {
//            // 3.1.获取类型id
//            Long typeId = entry.getKey();
//            String key = SHOP_GEO_KEY + typeId;
//            // 3.2.获取同类型的店铺的集合
//            List<Shop> value = entry.getValue();
//            List<RedisGeoCommands.GeoLocation<String>> locations = new ArrayList<>(value.size());
//            // 3.3.写入redis GEOADD key 经度 纬度 member
//            for (Shop shop : value) {
//                // stringRedisTemplate.opsForGeo().add(key, new Point(shop.getX(), shop.getY()), shop.getId().toString());
//                locations.add(new RedisGeoCommands.GeoLocation<>(
//                        shop.getId().toString(),
//                        new Point(shop.getX(), shop.getY())
//                ));
//            }
//            stringRedisTemplate.opsForGeo().add(key, locations);
//        }
//    }
//
//
//
//
//}
