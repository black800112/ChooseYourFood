package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping ("/api")
public class chooseyourfoodcontroller 
{
    @GetMapping("/hello")
    public String sayHello() 
    {
        return "歡迎來到 ChooseYourFood 點餐系統！後端 API 連線成功！";
    }
}