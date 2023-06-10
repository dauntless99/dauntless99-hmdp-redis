package com.yang.config;

import com.yang.filter.AccessLimitInterceptor;
import com.yang.filter.LoginInterceptor;
import com.yang.filter.RefreshTokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * MVC配置文件
 *
 * @author yang
 * @since 2022-10-22
 */
@Configuration
public class MvcConfig implements WebMvcConfigurer {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private AccessLimitInterceptor accessLimitInterceptor;

    /**
     * 添加拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //第一个拦截器，拦截全部请求用户刷新token有效期
        registry.addInterceptor(new RefreshTokenInterceptor(stringRedisTemplate)).addPathPatterns("/**").order(0);

        //第二个拦截器，用于判断用户是否登录，拦截一些没登陆无法使用的请求
        registry.addInterceptor(new LoginInterceptor()).excludePathPatterns(
                "/shop/**",
                "/voucher/**",
                "/shop-type/**",
                "/upload/**",
                "/blog/hot",
                "/user/code",
                "/user/login"
        ).order(1);

        //第三个拦截器，用于对某些操作进行限流，防止服务器崩溃
        registry.addInterceptor(accessLimitInterceptor);
    }
}
