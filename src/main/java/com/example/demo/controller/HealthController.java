package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// 健康檢查:前端一打開網頁就呼叫這裡,用來「叫醒」休眠中的後端(Render 免費方案閒置會休眠),
// 也用來確認後端醒了沒。不用登入、不查資料庫,回應很快
@RestController
public class HealthController
{
    @GetMapping("/api/health")
    public String health()
    {
        return "ok";
    }
}
