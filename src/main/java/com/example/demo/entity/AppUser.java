package com.example.demo.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

// 用 Google 登入過的使用者,一個人一筆。
// 資料表叫 app_user,因為 user 在很多資料庫裡是保留字,直接用會出錯
@Entity
@Table(name = "app_user")
@Data
public class AppUser
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Google 帳號的固定編號(sub)。Email 可能會改,這個不會變,所以用它來認人
    @Column(nullable = false, unique = true, length = 64)
    private String googleSub;

    private String email;
    private String name;

    @Column(length = 500)
    private String pictureUrl; // 大頭貼網址

    @CreationTimestamp
    private LocalDateTime createdAt;
}
