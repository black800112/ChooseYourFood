package com.example.demo.dto;

// 登入成功後回傳:token 是我們網站的「通行證」(JWT),之後每次呼叫 API 都要附上
public record LoginResponse(String token, UserInfo user)
{
}
