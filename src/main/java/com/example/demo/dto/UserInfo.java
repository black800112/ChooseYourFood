package com.example.demo.dto;

// 回傳給前端的使用者資料(顯示在右上角)
public record UserInfo(String name, String email, String pictureUrl)
{
}
