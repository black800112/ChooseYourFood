package com.example.demo.exception;

// 沒登入、或登入資料不正確 → 回傳 401
public class UnauthorizedException extends RuntimeException
{
    public UnauthorizedException(String message)
    {
        super(message);
    }
}
