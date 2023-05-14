package com.yang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yang.entity.Blog;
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
public interface BlogMapper extends BaseMapper<Blog> {

    boolean setLikeds(@Param("id") Long id, @Param("like") int liked);

    List<Blog> pageFindAll(@Param("current") Integer current,@Param("pageSize") int pageSize);

    List<Blog> queryBlogPages(@Param("current")  Integer current,
                              @Param("userId")   Long userId,
                              @Param("pageSize") Integer pageSize);
}
