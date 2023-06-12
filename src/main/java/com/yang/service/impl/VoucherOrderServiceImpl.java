//package com.yang.service.impl;
//
//import cn.hutool.core.bean.BeanUtil;
//import com.yang.domain.dto.Result;
//
//import com.yang.domain.entity.VoucherOrder;
//import com.yang.mapper.SeckillVoucherMapper;
//import com.yang.mapper.VoucherOrderMapper;
//import com.yang.service.IVoucherOrderService;
//import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
//import com.yang.utils.RedisIdWorker;
//import com.yang.utils.UserHolder;
//import org.redisson.api.RLock;
//import org.redisson.api.RedissonClient;
//import org.springframework.core.io.ClassPathResource;
//import org.springframework.data.redis.connection.stream.*;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.data.redis.core.script.DefaultRedisScript;
//import org.springframework.stereotype.Service;
//import javax.annotation.PostConstruct;
//import javax.annotation.Resource;
//import java.time.Duration;
//import java.util.Collections;
//import java.util.List;
//import java.util.Map;
//import java.util.Objects;
//import java.util.concurrent.*;
//
//import static com.yang.Constants.RedisConstants.LOCK_ORDER_KEY;
//import static com.yang.enums.AppHttpCodeEnum.ORDER_EXISTS;
//import static com.yang.enums.AppHttpCodeEnum.STOCK_NULL;
//
//
///**
// * <p>
// *  服务实现类
// * </p>
// *
// * @author yang
// * @since 2022-10-22
// */
//@Service
//public class VoucherOrderServiceImpl extends ServiceImpl<VoucherOrderMapper, VoucherOrder> implements IVoucherOrderService {
//
//    @Resource
//    private SeckillVoucherMapper seckillVoucherMapper;
//    @Resource
//    private RedisIdWorker redisIdWorker;
//    @Resource
//    private VoucherOrderMapper voucherOrderMapper;
//    @Resource
//    private StringRedisTemplate stringRedisTemplate;
//    @Resource
//    private RedissonClient redissonClient;
//
//    /**
//     * 秒杀的lua脚本
//     */
//    //lua脚本
//    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;
//
//
//    static {
//        SECKILL_SCRIPT = new DefaultRedisScript<>();
//        SECKILL_SCRIPT.setLocation(new ClassPathResource("seckill.lua"));
//        SECKILL_SCRIPT.setResultType(Long.class);
//    }
//
//    /**
//     * 创建线程池，用来异步创建订单
//     */
//    private static final ThreadPoolExecutor SECKILL_ORDER_EXECUTOR = new ThreadPoolExecutor(
//            5,
//            10,
//            100,
//            TimeUnit.SECONDS,
//            new ArrayBlockingQueue<>(10),
//            new ThreadFactory() {
//                @Override
//                public Thread newThread(Runnable r) {
//                    return new Thread(r,"yang"+hashCode());
//                }
//            },
//            new ThreadPoolExecutor.AbortPolicy()
//    );
//
//    /**
//     * 在bean初始化之前，初始化线程池
//     */
//    @PostConstruct
//    private void init() {
//        SECKILL_ORDER_EXECUTOR.submit(new VoucherOrderHandler());
//    }
//
//    private class VoucherOrderHandler implements Runnable {
//        @Override
//        public void run() {
//            while (true) {
//                try {
//                    // 1.获取消息队列中的订单信息
//                    List<MapRecord<String, Object, Object>> list = stringRedisTemplate.opsForStream().read(
//                            Consumer.from("g1", "c1"),
//                            StreamReadOptions.empty().count(1).block(Duration.ofSeconds(2)),
//                            StreamOffset.create("stream.orders", ReadOffset.lastConsumed())
//                    );
//                    // 2.判断订单信息是否为空
//                    if (list == null || list.isEmpty()) {
//                        // 如果为null，说明没有消息，继续下一次循环
//                        continue;
//                    }
//                    //3.解析数据 key是消息id，value是map集合
//                    MapRecord<String, Object, Object> record = list.get(0);
//                    //拿到map集合转换为voucherOrder
//                    Map<Object, Object> value = record.getValue();
//                    VoucherOrder voucherOrder = BeanUtil.fillBeanWithMap(value, new VoucherOrder(), true);
//                    // 4.创建订单
//                    createVoucherOrder(voucherOrder);
//                    // 5.确认消息，说明这条消息已经被消费了
//                    stringRedisTemplate.opsForStream().acknowledge("s1", "g1", record.getId());
//                } catch (Exception e) {
//                    log.error("处理订单异常", e);
//                    //消息确认处理异常，继续处理
//                    handlePendingList();
//                    break;
//                }
//            }
//        }
//
//        private void handlePendingList() {
//            while (true) {
//                try {
//                    // 1.获取pending-list中的订单信息 XREADGROUP GROUP g1 c1 COUNT 1 BLOCK 2000 STREAMS s1 0
//                    List<MapRecord<String, Object, Object>> list = stringRedisTemplate.opsForStream().read(
//                            Consumer.from("g1", "c1"),
//                            StreamReadOptions.empty().count(1),
//                            StreamOffset.create("stream.orders", ReadOffset.from("0"))
//                    );
//                    // 2.判断订单信息是否为空
//                    if (list == null || list.isEmpty()) {
//                        // 如果为null，说明没有异常消息，结束循环
//                        break;
//                    }
//                    // 解析数据
//                    MapRecord<String, Object, Object> record = list.get(0);
//                    Map<Object, Object> value = record.getValue();
//                    VoucherOrder voucherOrder = BeanUtil.fillBeanWithMap(value, new VoucherOrder(), true);
//                    // 3.创建订单
//                    createVoucherOrder(voucherOrder);
//                    // 4.确认消息 XACK
//                    stringRedisTemplate.opsForStream().acknowledge("s1", "g1", record.getId());
//                } catch (Exception e) {
//                    log.error("处理订单异常", e);
//                    break;
//                }
//            }
//        }
//
//    }
//
//    @Override
//    public Result seckillVoucher(Long voucherId) {
//        //1.获取参数
//        Long userId = UserHolder.getUser().getId();
//        long orderId = redisIdWorker.nextId("order");
//
//        //2.执行lua脚本
//        Long result = stringRedisTemplate.execute(SECKILL_SCRIPT,
//                Collections.emptyList(),
//                voucherId.toString(), userId.toString(), String.valueOf(orderId));
//
//        //3.判断结果是否为0
//        int flag = Objects.requireNonNull(result).intValue();
//
//        if (flag != 0){
//            return Result.fail(flag == 1 ? STOCK_NULL : ORDER_EXISTS);
//        }
//
//        //5.返回订单信息
//        return Result.ok(orderId);
//    }
//
//    public void createVoucherOrder(VoucherOrder voucherOrder) {
//
//        Long voucherId = voucherOrder.getVoucherId();
//        Long userId = voucherOrder.getUserId();
//
//        //1.创建锁对象
//        RLock redisLock = redissonClient.getLock(LOCK_ORDER_KEY + userId);
//
//        //2.尝试获取分布式锁
//        boolean isLock = redisLock.tryLock();
//
//        //3.获取锁失败，返回
//        if (!isLock){
//            log.error("用户已经在创建订单啦！");
//            return;
//        }
//
//        //4.成功，查询订单，安全性检测
//        try {
//
//            int count = voucherOrderMapper.findVoucherOrder(voucherId, userId);
//            //判断用户是否已经下单了
//            if (count > 0){
//                log.error("你已经买过一次了");
//                return;
//            }
//            //扣减库存-1（使用了乐观锁）
//            boolean success = seckillVoucherMapper.updateStock(voucherId);
//
//            //扣减失败
//            if (!success){
//                log.error("库存不足");
//                return;
//            }
//
//            //7.创建订单
//            save(voucherOrder);
//        }finally {
//            redisLock.unlock();
//        }
//
//    }
//}
