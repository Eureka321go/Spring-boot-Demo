package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

//@RestController: 声明这个类负责处理 HTTP 请求。
@RestController
public class HelloController {
    //@GetMapping: 声明 GET 请求路径。
    @GetMapping("/hello")
    public String hello(){
        return "hello Spring boot";
    }
}
