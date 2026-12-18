package com.example.demo.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import lombok.Data;
import jakarta.persistence.Column;

@Entity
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
   @Column(unique = true)
   private String googlePlaceId;
   private String mapsUrl;
   private String note;
   @CreationTimestamp 
   private LocalDateTime createdAt;

}
