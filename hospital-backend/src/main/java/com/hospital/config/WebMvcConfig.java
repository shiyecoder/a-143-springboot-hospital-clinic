package com.hospital.config;

import com.hospital.interceptor.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

import javax.annotation.Resource;

/**
 * Web MVC 配置类
 * <p>
 * 用于配置跨域（CORS）、静态资源映射、拦截器等 Web 相关设置。
 * 实现 WebMvcConfigurer 接口以自定义 Spring MVC 的默认行为。
 * </p>
 *
 * @author hospital
 * @since 1.0.0
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** JWT 拦截器：用于验证请求中的 Token */
    @Resource
    private JwtInterceptor jwtInterceptor;

    /**
     * 配置跨域请求（CORS）
     * <p>
     * 允许前端开发服务器（localhost:5177）跨域访问后端接口，
     * 支持所有 HTTP 方法和请求头，并允许携带凭证（如 Cookie）。
     * </p>
     *
     * @param registry CORS 注册器
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                // 允许的前端来源地址
                .allowedOrigins("http://localhost:5177", "http://localhost:5178", "http://localhost:5179")
                // 允许所有 HTTP 方法（GET、POST、PUT、DELETE 等）
                .allowedMethods("*")
                // 允许所有请求头
                .allowedHeaders("*")
                // 允许携带凭证信息（Cookie、Authorization 等）
                .allowCredentials(true);
    }

    /**
     * 配置静态资源映射
     * <p>
     * 将 /files/** 路径映射到本地文件系统目录，
     * 用于访问上传的文件（如头像、报告等）。
     * </p>
     *
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/files/**")
                // 映射到本地文件系统路径
                .addResourceLocations("file:./");
    }

    /**
     * 配置拦截器
     * <p>
     * 注册 JWT 拦截器，对所有接口进行 Token 验证，
     * 但排除登录注册（/api/auth/**）和文件访问（/api/file/**）等无需认证的接口。
     * </p>
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                // 拦截所有请求路径
                .addPathPatterns("/**")
                // 排除不需要认证的接口路径
                .excludePathPatterns(
                        "/api/auth/**",   // 认证相关接口（登录、注册等）
                        "/api/file/**",   // 文件上传下载接口
                        "/files/**"       // 静态资源文件访问
                );
    }
}
