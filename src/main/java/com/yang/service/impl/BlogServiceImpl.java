package com.yang.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.yang.domain.dto.Result;
import com.yang.domain.dto.ScrollResult;
import com.yang.domain.dto.UserDTO;
import com.yang.domain.entity.Blog;
import com.yang.domain.entity.Follow;
import com.yang.domain.entity.User;
import com.yang.enums.AppHttpCodeEnum;
import com.yang.mapper.BlogMapper;
import com.yang.mapper.FollowMapper;
import com.yang.service.IBlogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.service.IUserService;
import com.yang.Constants.SystemConstants;
import com.yang.utils.UserHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.yang.Constants.RedisConstants.*;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
@Service
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements IBlogService {

    @Resource
    private IUserService userService;
    @Resource
    private BlogMapper blogMapper;
    @Resource
    private FollowMapper followMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;


    @Override
    public Result queryBlogById(Long id) {
        //1.根据id查询blog
        Blog blog = getById(id);
        //2.判断是否存在
        Assert.isFalse(blog == null, String.valueOf(AppHttpCodeEnum.BLOG_NULL));
        //3.查询blog的用户
        queryBlogUser(blog);
        //4.判断当前用户有没有对这篇博客点过攒
        isBlogLiked(blog);

        return Result.ok(blog);
    }

    private void queryBlogUser(Blog blog) {
        //拿到博客的用户id(外键)
        Long userId = blog.getUserId();
        //根据用户id查询用户信息
        User user = userService.getById(userId);
        //设置博客作者名称
        blog.setName(user.getNickName());
        //设置博客作者头像
        blog.setIcon(user.getIcon());
    }

    /**
     * 判断当前用户有没有对这篇博客点过攒
     * @param blog 博客
     */
    private void isBlogLiked(Blog blog) {
        //1.获取登录用户
        UserDTO user = UserHolder.getUser();

        if (user == null){
            return;
        }
        Long userId = user.getId();
        //2.判断是否点过赞
        String key = BLOG_LIKED_KEY + blog.getId();
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        blog.setIsLike(score!=null);
    }

    @Override
    public Result likeBlog(Long id) {
        //1.获取登录用户
        Long userId = UserHolder.getUser().getId();

        //2.拿到key,判断当前用户是否已经点赞
        String key = BLOG_LIKED_KEY + id;
        Double scope = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        //3.没有点赞，就执行点赞逻辑
        if (scope == null){
            //3.1redis点赞数+1
            Long isSuccess = stringRedisTemplate.opsForHash().increment(BLOG_LIKED_CNT_KEY, id.toString(), 1);
            //3.2将该用户存入redis的set集合里面
            if (isSuccess > 0){
                stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
            }
        }
        //4.点过赞了，则取消点赞
        else {
            //4.1数据库点赞数-1
            Long isSuccess = stringRedisTemplate.opsForHash().increment(BLOG_LIKED_CNT_KEY, id.toString(), -1);
            //4.2移除该用户
            if (isSuccess > 0){
                stringRedisTemplate.opsForZSet().remove(key,userId.toString());
            }
        }
        return Result.ok();
    }

    @Override
    public Result saveBlog(Blog blog) {
        //1.获取登录用户
        Long userId = UserHolder.getUser().getId();
        blog.setUserId(userId);

        //2.保存笔记到数据库
        boolean success = save(blog);

        if (!success){
            return Result.ok(AppHttpCodeEnum.ADD_BLOG_LOSER);
        }
        //3.找到笔记作者的所有粉丝
        List<Follow> follows = followMapper.selectAllFollow(userId);

        //4.将笔记id告诉粉丝，说明博主更新了
        for (Follow follow : follows){
            //拿到用户id
            Long id = follow.getUserId();
            //推送到用户的收件箱
            String key = FEED_KEY + id;

            stringRedisTemplate.opsForZSet().add(key,blog.getId().toString(),System.currentTimeMillis());
        }

        //返回博客id
        return Result.ok(blog.getId());

    }

    @Override
    public Result queryHotBlog(Integer current) {
        //分页查询博客信息
        List<Blog> records = blogMapper.pageFindAll(current,SystemConstants.MAX_PAGE_SIZE);

        //将作者信息和是否点赞添加进去进行完善
        records.forEach(blog -> {
            Object likes = stringRedisTemplate.opsForHash().get(BLOG_LIKED_CNT_KEY, blog.getId().toString());
            blog.setLiked(Integer.valueOf(Objects.requireNonNull(likes).toString()));
            this.queryBlogUser(blog);
            this.isBlogLiked(blog);
        });

        return Result.ok(records);
    }

    @Override
    public Result queryBlogLikes(Long id) {
        String key = BLOG_LIKED_KEY + id;
        //1.查询点赞用户的前五名
        Set<String> range5 = stringRedisTemplate.opsForZSet().range(key, 0, 4);

        if (range5 == null){
            return Result.fail(AppHttpCodeEnum.NULL_USER_LIKE);
        }
        //2.解析出其中的用户id
        List<Long> idList = range5.stream().map(Long::valueOf).collect(Collectors.toList());

        //4.判断有没有人点赞
        if (idList.isEmpty()){
            return Result.fail(AppHttpCodeEnum.NULL_USER_LIKE);
        }

        //3.根据id拿到用户
        List<UserDTO> userDTOs = new ArrayList<>();

        //将User-->UserDTO
        for (User user : userService.listByIds(idList)) {
            UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
            userDTOs.add(userDTO);
        }
        //4.返回点赞的人数
        return Result.ok(userDTOs);
    }

    @Override
    public Result queryBlogOfFollow(Long max, Integer offset) {
        //1.获取当前用户
        Long userId = UserHolder.getUser().getId();
        String key  = FEED_KEY + userId;

        //2.查询收件箱
        Set<ZSetOperations.TypedTuple<String>> typedTuples =
                stringRedisTemplate.opsForZSet().reverseRangeByScoreWithScores(key, 0, max, offset, 2);

        //3.收件箱非空判断
        if (typedTuples == null || typedTuples.isEmpty()) {
            return Result.ok();
        }

        //4.解析收件箱数据
        List<Long> ids = new ArrayList<>(typedTuples.size());
        long minTime = 0;
        int os = 1;

        for (ZSetOperations.TypedTuple<String> tuple : typedTuples) {
            // 4.1.获取id
            ids.add(Long.valueOf(Objects.requireNonNull(tuple.getValue())));
            // 4.2.获取分数(时间戳）
            long time = Objects.requireNonNull(tuple.getScore()).longValue();
            if(time == minTime){
                os++;
            }else{
                minTime = time;
                os = 1;
            }
        }

        os = minTime == max ? os : os + offset;
        // 5.根据id查询blog
        String idStr = StrUtil.join(",", ids);

        List<Blog> blogs = query().in("id", ids).last("ORDER BY FIELD(id," + idStr + ")").list();

        for (Blog blog : blogs) {
            // 5.1.查询blog有关的用户
            queryBlogUser(blog);
            // 5.2.查询blog是否被点赞
            isBlogLiked(blog);
        }

        // 6.封装并返回
        ScrollResult r = new ScrollResult();
        r.setList(blogs);
        r.setOffset(os);
        r.setMinTime(minTime);

        return Result.ok(r);
    }

    @Override
    public Result queryBlogByUserId(Integer current, Long id) {

        //根据用户查看他的博客，按照点赞量排行
        List<Blog> blogList = blogMapper.queryBlogPages(current, id, SystemConstants.MAX_PAGE_SIZE);

        return Result.ok(blogList);
    }
}
