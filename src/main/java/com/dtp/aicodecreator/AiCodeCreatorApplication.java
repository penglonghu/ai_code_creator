package com.dtp.aicodecreator;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * Spring Boot应用程序主类
 * 使用@SpringBootApplication注解标记这是一个Spring Boot应用程序
 * 使用@EnableAspectJAutoProxy注解启用Spring AOP功能，并设置exposeProxy为true，允许在Bean内部访问代理对象
 */
@SpringBootApplication
@EnableAspectJAutoProxy(exposeProxy = true)
@MapperScan("com.dtp.aicodecreator.mapper")
public class AiCodeCreatorApplication {

    /**
     * 程序入口方法
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 启动Spring Boot应用程序
        SpringApplication.run(AiCodeCreatorApplication.class, args);
    }

}
