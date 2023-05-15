package 项目面试.项目难点;


public class demo {
    /* 再写这个项目的时候遇到了什么问题？
     *
     * 问题一：  在使用消息队列的时候，使用json的消息转换器转换出现了问题
     *         问题是再进行反序列化时候，LocalDateTime类型数据无法识别
     * 解决方案：使用 @JsonDeserialize 和 @JsonSerialize 指定转换类型
     *
     * 问题二：redis宕机了
     * 解决方案：首先确定是否宕机了，可以通过客户端工具去查看，或者是使用Linux连接工具查看
     *         确认宕机了之后判断原因，内存不足因为redis是基于内存的数据库，内存不足会导致redis宕机
     *         可以通过调整redis的最大内存参数来调整，cpu使用过高，优化应用正序来缓解此问题
     */
    /*
    // 创建Redisson客户端，并连接到Redis节点
        Config config = new Config();
        config.useSingleServer().setAddress("redis://127.0.0.1:6379");

        RedissonClient redisson = Redisson.create(config);

        // 创建布隆过滤器对象
        RBloomFilter<String> bloomFilter = redisson.getBloomFilter("bloom-filter");

        // 初始化布隆过滤器，设置容量为10000，误判率为0.01
        bloomFilter.tryInit(10000, 0.01);

        // 添加数据到过滤器中
        bloomFilter.add("hello");
        bloomFilter.add("world");

        // 判断数据是否在布隆过滤器中
        System.out.println(bloomFilter.contains("hello")); // true
        System.out.println(bloomFilter.contains("redisson")); // false

        // 关闭Redisson客户端连接
redisson.shutdown();
     */


}
