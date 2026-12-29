package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.Data;
import jakarta.persistence.Column;

// 同一個人不能重複收藏同一間 Google 店家;不同人可以收藏同一間
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = { "user_id", "google_place_id" }))
@Data
public class FavoriteRestaurant 
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;
   @NotBlank(message = "名稱不能空白")
   @Column(nullable = false, length = 100)
   private String name; 
   private String address;
   @NotBlank(message = "類型不能空白")
   @Column(nullable = false, length = 30)
   private String category;
   private Integer priceLevel;
   @Column(name = "google_place_id")
   private String googlePlaceId;
   private String mapsUrl;
   private String note;
   @CreationTimestamp 
   private LocalDateTime createdAt;

   // 這筆收藏是誰的。很多筆收藏(Many)屬於同一個使用者(One)
   // LAZY:查收藏時先不查使用者資料,用到才查;@JsonIgnore:回傳給前端時不包含使用者資料
   @ManyToOne(fetch = FetchType.LAZY, optional = false)
   @JoinColumn(name = "user_id", nullable = false)
   @JsonIgnore
   private AppUser user;

}
