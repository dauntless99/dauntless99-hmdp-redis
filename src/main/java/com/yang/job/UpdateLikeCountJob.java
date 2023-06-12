package com.yang.job;

import com.yang.domain.entity.Blog;
import com.yang.mapper.BlogMapper;
import com.yang.service.IBlogService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.yang.Constants.RedisConstants.BLOG_LIKED_CNT_KEY;

@Component
public class UpdateLikeCountJob {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private IBlogService blogService;
    
    @Scheduled(cron = "0/30 * * * * ?")
    public void updateViewCount() {
        System.out.println("游览量更新开始执行");
        //1.获取到redis里面的游览量
        Map<Object, Object> likeMapCount = stringRedisTemplate.opsForHash().entries(BLOG_LIKED_CNT_KEY);
        //2.map-->转换list
        List<Blog> blogs = likeMapCount.entrySet().stream()
                .map(blog -> new Blog(Long.valueOf(blog.getKey().toString()),
                        Integer.valueOf(blog.getValue().toString())))
                .collect(Collectors.toList());

        //3.更新到数据库
        blogService.updateBatchById(blogs);
    }
}
