package com.dtp.aicodecreator.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

/**
 * 跨域配置
 *
 * @author dtp
 * @date 2024/6/12 17:00
 * @description 跨域配置类，允许所有来源的跨域请求
 * 通过实现WebMvcConfigurer接口并重写addCorsMappings方法来配置跨域请求的规则
 * 允许所有路径（/**）的跨域请求，允许所有来源（*），允许GET、HEAD、POST、PUT、DELETE、OPTIONS方法，允许携带凭证，设置预检请求的缓存时间为3600秒，允许所有请求头
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")

                .allowCredentials(true)
                //放行哪些域名 必须用allowedOriginPatterns方法，不能用allowedOrigins方法，与allowedOrigins("*")冲突，导致无法放行携带cookie的请求
                .allowedOriginPatterns("*")
                .maxAge(3600)
                .allowedHeaders("*")
                .exposedHeaders("*")
                .allowedMethods("GET", "HEAD", "POST", "PUT", "DELETE", "OPTIONS");
    }
}
