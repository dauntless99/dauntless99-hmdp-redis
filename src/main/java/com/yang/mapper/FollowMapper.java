package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.entity.Follow;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author yang
 * @since 2021-12-22
 */
public interface FollowMapper extends BaseMapper<Follow> {

    List<Follow> selectAllFollow(Long id);


    boolean deleteFollow(@Param("userId") Long userId, @Param("followUserId") Long followUserId);

    Integer findCount(@Param("userId") Long userId, @Param("followUserId") Long followUserId);
}
