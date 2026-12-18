package com.example.demo.exception;

// 前端傳來的參數不合理(例如半徑太大),回 400
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
