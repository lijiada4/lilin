package com.p3r.config;

import com.p3r.interceptor.AdminInterceptor;
import com.p3r.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web 相关配置：把登录拦截器挂到指定的接口路径上
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Autowired
    private AdminInterceptor adminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                // 需要登录才能访问的接口
                .addPathPatterns(
                        "/api/user/current",
                        "/api/user/logout",
                        "/api/message/**",
                        "/api/favorite/**"
                )
                // 例外：留言列表游客也能看。
                // excludePathPatterns 的优先级高于 addPathPatterns，所以这一条会放行。
                .excludePathPatterns("/api/message/list");

        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/api/admin/**");
    }

}
