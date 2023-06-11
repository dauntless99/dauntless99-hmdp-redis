package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.domain.entity.User;
import org.apache.ibatis.annotations.Param;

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
}
