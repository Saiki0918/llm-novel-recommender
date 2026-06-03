package com.novel.recommendation.config;

import com.novel.recommendation.entity.Novel;
import com.novel.recommendation.service.NovelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private NovelService novelService;

    @Override
    public void run(String... args) throws Exception {
        // 禁用测试数据初始化，避免修改用户现有数据库
        System.out.println("数据初始化已禁用，使用用户现有数据库");
    }
}