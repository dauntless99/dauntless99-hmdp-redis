package com.yang.mapper;

import com.yang.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author yang
 * @since 2022-12-22
 */
public interface UserMapper extends BaseMapper<User> {

    User findUserByPhone(String phone);

    void saveUser(User user);
}
