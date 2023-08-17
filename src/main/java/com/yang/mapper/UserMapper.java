package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.domain.dto.UserDTO;
import com.yang.domain.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author yang
 * @since 2022-10-22
 */
public interface UserMapper extends BaseMapper<User> {
    /**
     * 根据电话查询用户
     * @param phone 电话号码
     * @return 用户信息
     */
    User findUserByPhone (@Param("phone") String phone);

    /**
     * 新增用户实体类
     * @param user 用户实体类
     * @return 新增结果
     */
    int saveUser(User user);

    /**
     * 获取用户信息
     * @param userId 用户id
     * @return 用户信息
     */
    User getUserInFoById(@Param("userId") Long userId);


    /**
     * 根据id集合查询用户结合
     * @param userIdList 用户id集合
     * @return userDto集合
     */
    List<UserDTO> selectUsersById(@Param("userIdList") List<Long> userIdList);
}
