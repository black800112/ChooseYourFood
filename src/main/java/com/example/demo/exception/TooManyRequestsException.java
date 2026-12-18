package com.example.demo.exception;

// 今天呼叫 Google 的次數已達上限,回 429
public class TooManyRequestsException extends RuntimeException {
    public TooManyRequestsException(String message) {
        super(message);
    }
}
