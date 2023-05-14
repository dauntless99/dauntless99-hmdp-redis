package com.yang.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yang.dto.Result;
import com.yang.entity.Blog;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
public interface IBlogService extends IService<Blog> {

    Result queryBlogById(Long id);

    Result likeBlog(Long id);

    Result saveBlog(Blog blog);

    Result queryHotBlog(Integer current);

    Result queryBlogLikes(Long id);

    Result queryBlogOfFollow(Long max, Integer offset);

    Result queryBlogByUserId(Integer current, Long id);
}
