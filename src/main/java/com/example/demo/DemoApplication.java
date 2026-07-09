package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

//@SpringBootApplication 可以先理解成三件事：
//
//标记这是一个 Spring Boot 应用。
//从当前包 com.example.demo 往下扫描组件。
//根据 pom.xml 里的依赖自动配置应用。


@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

}
