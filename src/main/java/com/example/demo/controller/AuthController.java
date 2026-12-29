package com.example.demo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.GoogleLoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.dto.UserInfo;
import com.example.demo.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController
{
    private final AuthService authService;

    public AuthController(AuthService authService)
    {
        this.authService = authService;
    }

    // POST /api/auth/google:用 Google 的證明換我們網站的通行證(不用登入就能呼叫)
    @PostMapping("/google")
    public LoginResponse loginWithGoogle(@Valid @RequestBody GoogleLoginRequest request)
    {
        return authService.loginWithGoogle(request.credential());
    }

    // GET /api/auth/me:我是誰(要帶通行證)
    @GetMapping("/me")
    public UserInfo me(@AuthenticationPrincipal Jwt jwt)
    {
        return authService.getUserInfo(CurrentUser.id(jwt));
    }
}
