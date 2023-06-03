package com.yang.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.yang.domian.dto.Result;
import com.yang.domian.dto.UserDTO;
import com.yang.domian.entity.Follow;
import com.yang.domian.entity.User;
import com.yang.mapper.FollowMapper;
import com.yang.service.IFollowService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yang.service.IUserService;
import com.yang.utils.UserHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.yang.Constants.RedisConstants.FOLLOWS_KEY;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
@Service
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements IFollowService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private FollowMapper followMapper;
    @Resource
    private IUserService userService;

    @Override
    public Result follow(Long followUserId, Boolean isFollow) {
        //1.获取到登录用户
        Long userId = UserHolder.getUser().getId();
        String key = FOLLOWS_KEY + userId;
        //2.判断是否关注
        if (isFollow){
            //3.没有关注，执行关注逻辑
            Follow follow = new Follow();
            follow.setUserId(userId);
            follow.setFollowUserId(followUserId);

            boolean success = save(follow);

            //关注成功，存入到redis的zet集合
            if (success){
                stringRedisTemplate.opsForSet().add(key,followUserId.toString());
            }

        }else{
            //4.已经关注，执行取关逻辑
            boolean success = followMapper.deleteFollow(userId, followUserId);

            if (success){
                stringRedisTemplate.opsForSet().remove(key,followUserId.toString());
            }
        }
        return Result.ok();
    }

    @Override
    public Result isFollow(Long followUserId) {
        //1.获取到登录用户
        Long userId = UserHolder.getUser().getId();

        //2.判断当前用户是否关注
        Integer count = followMapper.findCount(userId, followUserId);

        //3.返回是否关注
        return Result.ok(count > 0);
    }

    @Override
    public Result followCommons(Long followUserId) {
        //1.获取当前登录的用户
        Long userId = UserHolder.getUser().getId();
        String key1 = FOLLOWS_KEY + userId;

        //2.拿到博主的key
        String key2 = FOLLOWS_KEY + userId;

        //3.找出两个用户的关注交集
        Set<String> intersect = stringRedisTemplate.opsForSet().intersect(key1, key2);

        //4.两个人没有共同关注
        if (intersect == null || intersect.isEmpty()){

            return Result.ok(Collections.emptyList());
        }

        //5.有共同关注,解析出id集合
        List<Long> userIdList = intersect.stream().map(Long::valueOf).collect(Collectors.toList());
        List<UserDTO> userDTOList = new ArrayList<>();

        for (Long id : userIdList){
            User user = userService.getById(id);
            UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
            userDTOList.add(userDTO);
        }

        return Result.ok(userDTOList);
    }
}
