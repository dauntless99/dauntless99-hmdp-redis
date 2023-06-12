package com.yang.Runner;

import com.yang.domain.entity.Blog;
import com.yang.mapper.BlogMapper;
import com.yang.service.RedisService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.yang.Constants.RedisConstants.BLOG_LIKED_CNT_KEY;

@Component
public class ViewCountRunner implements CommandLineRunner {
    
    @Resource
    private BlogMapper blogMapper;
    
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    
    @Override
    public void run(String... args) {
        //查询出所有的博客，将博客id和点赞量
        List<Blog> blogs = blogMapper.selectList(null);

        //转换为map
        Map<String, String> blogLikedMap = new HashMap<>(blogs.size());

        blogs.forEach(blog -> blogLikedMap.put(blog.getId().toString(),blog.getLiked().toString()));

        //写入到redis
        stringRedisTemplate.opsForHash().putAll(BLOG_LIKED_CNT_KEY,blogLikedMap);
    }
}