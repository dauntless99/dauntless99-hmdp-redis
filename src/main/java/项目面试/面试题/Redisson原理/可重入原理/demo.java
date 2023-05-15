package 项目面试.面试题.Redisson原理.可重入原理;

public class demo {
    /* redisson的可重入机制
     * 是通过一个hash结构来存储锁的，大key表示锁是否存在，小key表示这把锁被哪个线程给拿到了
     * value表示这把锁重入次数，每重入一次就加+1，释放一次就减一，当state=0时，释放锁
     *
     * 释放锁：则要通过大key和小key同时判断，这把锁是否属于自己，如果属于才能进行锁释放操作
     */
}
