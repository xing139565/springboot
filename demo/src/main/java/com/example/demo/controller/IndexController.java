package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class IndexController {

    /**
     * GET / → 默认首页
     * 访问 http://localhost:8090 就会看到这个内容
     */
    @GetMapping("/")
    public String index() {
        return "home页";
    }
}