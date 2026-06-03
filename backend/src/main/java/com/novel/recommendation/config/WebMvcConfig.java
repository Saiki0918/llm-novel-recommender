package com.novel.recommendation.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问路径，将covers目录映射为/covers
        // 使用绝对路径确保能正确访问
        registry.addResourceHandler("/covers/**")
                .addResourceLocations("file:D:/作业/毕设/项目/covers/")
                .setCachePeriod(3600)
                .resourceChain(true);
        
        // 配置avatars目录的静态资源访问
        registry.addResourceHandler("/avatars/**")
                .addResourceLocations("file:D:/作业/毕设/项目/avatars/")
                .addResourceLocations("classpath:/static/avatars/")
                .setCachePeriod(3600)
                .resourceChain(true);
    }
}
