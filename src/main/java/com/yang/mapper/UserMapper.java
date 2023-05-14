package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.entity.User;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author yang
 * @since 2021-12-22
 */
public interface UserMapper extends BaseMapper<User> {
    User findUserByPhone (@Param("phone") String phone);

    int saveUser(User user);
}
