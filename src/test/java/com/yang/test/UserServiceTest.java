package com.yang.test;

import com.google.common.collect.Lists;
import com.yang.mapper.BlogMapper;
import com.yang.mapper.UserBlogMapper;
import com.yang.service.IBlogService;
import com.yang.service.IUserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.annotation.Resource;
import java.util.List;

@SpringBootTest
public class UserServiceTest {
    @Resource
    private IUserService userService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private BlogMapper blogMapper;
    @Resource
    private UserBlogMapper userBlogMapper;
    @Resource
    private IBlogService blogService;
    @Test
    public void sendCodeTest(){
        System.out.println(userService.sendCode("12345"));
    }


    @Test
    void test() {
        //List<Long> idList = Lists.newArrayList(23L,24L,25L,26L,27L,4L,5L,6L,7L);
        //List<Long> idList = Lists.newArrayList(4L,5L,6L,7L);
        List<Long> idList = Lists.newArrayList(23L,24L,25L,26L,27L,28L,29L);
        idList.forEach(id -> blogService.likeBlog(id));
    }

    @Test
    void test2(){
        //updateLikeCountJob.flushedLikeCount();
        userBlogMapper.updateByUserIdAndBlogId(24L,1L,"1");
    }


}
