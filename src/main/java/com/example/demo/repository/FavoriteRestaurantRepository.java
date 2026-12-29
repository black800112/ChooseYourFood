package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.FavoriteRestaurant;

// 每個方法都帶 userId:只查得到、改得到「自己的」收藏
public interface FavoriteRestaurantRepository extends JpaRepository<FavoriteRestaurant, Long>
{
    List<FavoriteRestaurant> findByUserIdOrderByIdAsc(Long userId);

    Optional<FavoriteRestaurant> findByIdAndUserId(Long id, Long userId);

    boolean existsByUserIdAndGooglePlaceId(Long userId, String googlePlaceId);
}
