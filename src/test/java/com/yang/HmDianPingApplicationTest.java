package com.yang;


import com.yang.entity.Blog;
import com.yang.mapper.BlogMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import javax.annotation.Resource;
import java.util.List;


@SpringBootTest
public class HmDianPingApplicationTest {
    @Resource
    private BlogMapper blogMapper;
    @Test
    public void testSimpleQueue() {
        List<Blog> blogs = blogMapper.queryBlogPages(1, 2L, 5);

        blogs.forEach(System.out::println);

    }
}
