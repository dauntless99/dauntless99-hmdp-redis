package com.yang.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.yang.dto.Result;
import com.yang.dto.UserDTO;
import com.yang.entity.Blog;
import com.yang.entity.User;
import com.yang.mapper.BlogMapper;
import com.yang.service.IBlogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.service.IUserService;
import com.yang.utils.UserHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.yang.utils.RedisConstants.BLOG_LIKED_KEY;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements IBlogService {

    @Resource
    private IUserService userService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private BlogMapper blogMapper;

    /**
     * 根据id查询博客
     * @param id 博客id
     * @return 博客详细信息
     */
    @Override
    public Result queryBlogById(Long id) {
        //1.根据id查询blog
        Blog blog = getById(id);
        //2.判断是否存在
        if (blog == null){
            return Result.fail("笔记不存在");
        }
        //3.查询blog的用户
        queryBlogUser(blog);

        //4.判断当前用户有没有对这篇博客点过攒
        isBlogLiked(blog);

        return Result.ok(blog);
    }

    private void isBlogLiked(Blog blog) {
        //1.获取登录的用户id
        UserDTO userDTO = UserHolder.getUser();

        if (userDTO == null){
            log.error("当前并没有登录");
            return;
        }
        //2.拿到用户id,判断是否点过赞
        Long userId = userDTO.getId();
        String key = BLOG_LIKED_KEY + blog.getId();
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());

        //设置点赞,不为null就是点过赞
        blog.setIsLike(score!=null);
    }

    private void queryBlogUser(Blog blog) {
        //1.拿到博客的用户id(外键)
        Long userId = blog.getUserId();

        //2.通过id查询用户
        User user = userService.getById(userId);

        if (user == null){
            log.error("用户不存在");
            return;
        }
        //3.将用户信息设置进去
        //设置博客作者名称
        blog.setName(user.getNickName());
        //设置博客作者头像
        blog.setIcon(user.getIcon());
    }

    @Override
    public Result likeBlog(Long id) {
        //1.获取当前登录的用户
        Long userId = UserHolder.getUser().getId();

        //2.拿到key,判断当前用户是否已经点过赞,在以这个博客key，value为点赞用户里面
        String key = BLOG_LIKED_KEY + id;
        //3.拿到当前用户，在此博客里面的分值
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());

        //4.分值为null,进行点赞逻辑
        if (score == null){
            //4.1 数据库点赞数+1
            boolean success = blogMapper.setLikeds(id, 1);

            //4.2 点赞成功，将用户存入到分值里面
            if(success){
                stringRedisTemplate.opsForZSet().add(key,userId.toString(), System.currentTimeMillis());
            }

        }
        //5.分支不为null，进行取消点赞逻辑
        else {
            //4.1 数据库点赞数-1
            boolean success = blogMapper.setLikeds(id, -1);

            //4.2 取消点赞成功，将用户存从分值里面删除
            if(success){
                stringRedisTemplate.opsForZSet().remove(key,userId.toString());
            }
        }
        return Result.ok();
    }

    /**
     * 查询博客点赞人数的排行榜，根据时间排序
     * @param id 博客的id
     * @return 点赞人的集合
     */
    @Override
    public Result queryBlogLikes(Long id) {
        //1.通过id拿到key，去查询出sortSet
        String key = BLOG_LIKED_KEY + id;

        //2.查询出前五名的用户
        Set<String> rangeTOP5 = stringRedisTemplate.opsForZSet().range(key, 0, 4);

        if (rangeTOP5 == null){
            return null;
        }

        //3.解析出TOP里面的数据,拿到用户id集合
        List<Long> userIds = rangeTOP5.stream().map(Long::valueOf).collect(Collectors.toList());

        //4.通过id集合拿到User集合
        List<User> usersList = userService.listByIds(userIds);

        //5.User集合-->UserDTO集合
        List<UserDTO> userDTOList = usersList.stream().
                map(user -> BeanUtil.copyProperties(user, UserDTO.class)).
                collect(Collectors.toList());

        //6.返回数据
        return Result.ok(userDTOList);

    }

}
