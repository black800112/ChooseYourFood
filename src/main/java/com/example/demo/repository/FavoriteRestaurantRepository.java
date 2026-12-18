package com.example.demo.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.entity.FavoriteRestaurant;


public interface FavoriteRestaurantRepository extends JpaRepository<FavoriteRestaurant, Long>
{
    boolean existsByGooglePlaceId(String googlePlaceId);
}
