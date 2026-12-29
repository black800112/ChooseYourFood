package com.example.demo.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.FavoriteRequest;
import com.example.demo.entity.FavoriteRestaurant;
import com.example.demo.service.FavoriteRestaurantService;

import jakarta.validation.Valid;

// 這裡的 API 都要登入才能用(SecurityConfig 設定)。
// @AuthenticationPrincipal Jwt jwt:Spring Security 已經檢查過通行證,這裡直接拿到通行證的內容;
// 通行證裡的 subject 就是使用者 id(AuthService 發通行證時放進去的)
@RestController
@RequestMapping("/api/favorites")
public class FavoriteRestaurantController 
{
    private final FavoriteRestaurantService service;

    public FavoriteRestaurantController(FavoriteRestaurantService favoriteRestaurantService) 
    {
        this.service = favoriteRestaurantService;
    }

    @GetMapping
    public List<FavoriteRestaurant> findAllFavoriteRestaurants(@AuthenticationPrincipal Jwt jwt) 
    {
        return service.findAll(CurrentUser.id(jwt));
    }

    @GetMapping("/{id}")
    public FavoriteRestaurant findById(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) 
    {
        return service.findById(CurrentUser.id(jwt), id);
    }

    @PostMapping
    public FavoriteRestaurant create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody FavoriteRequest request) 
    {
        return service.save(CurrentUser.id(jwt), request);
    }

    @PutMapping("/{id}")
    public FavoriteRestaurant update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id, @Valid @RequestBody FavoriteRequest request) 
    {
        return service.update(CurrentUser.id(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) 
    {
        service.deleteById(CurrentUser.id(jwt), id);
    }
}
