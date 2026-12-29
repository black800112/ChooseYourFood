package com.example.demo.controller;

import org.springframework.security.oauth2.jwt.Jwt;

// 從通行證(JWT)拿出目前登入的使用者 id。通行證的 subject 存的是使用者 id(文字),轉成數字
final class CurrentUser
{
    private CurrentUser()
    {
    }

    static Long id(Jwt jwt)
    {
        return Long.valueOf(jwt.getSubject());
    }
}
