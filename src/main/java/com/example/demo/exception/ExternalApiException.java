package com.example.demo.exception;

// 呼叫 Google 失敗(金鑰錯誤、Google 掛掉、沒設定金鑰…),回 502
public class ExternalApiException extends RuntimeException {
    public ExternalApiException(String message) {
        super(message);
    }
}
