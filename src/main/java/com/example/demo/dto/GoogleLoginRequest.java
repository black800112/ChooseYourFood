package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;

// 前端登入時傳來的資料:credential 就是 Google 給的「證明」(ID token)
public record GoogleLoginRequest(@NotBlank(message = "缺少 Google 登入資料") String credential)
{
}
