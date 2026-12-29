package com.example.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.FavoriteRequest;
import com.example.demo.entity.FavoriteRestaurant;
import com.example.demo.exception.DuplicateException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.AppUserRepository;
import com.example.demo.repository.FavoriteRestaurantRepository;

// 每個方法都多了 userId(目前登入的人):只能看、改、刪「自己的」收藏。
// 別人的收藏一律當作「找不到」(404),不讓人知道那筆資料存在
@Service
public class FavoriteRestaurantService 
{
    private final FavoriteRestaurantRepository repository;
    private final AppUserRepository userRepository;

    public FavoriteRestaurantService(FavoriteRestaurantRepository repository, AppUserRepository userRepository) 
    {
        this.repository = repository;
        this.userRepository = userRepository;
    }

    public List<FavoriteRestaurant> findAll(Long userId) 
    {
        return repository.findByUserIdOrderByIdAsc(userId);
    }

    public FavoriteRestaurant findById(Long userId, Long id)
    {
        return repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("找不到這間餐廳"));
    }

    public FavoriteRestaurant save(Long userId, FavoriteRequest request)
    {
        // 1. 自己已經收藏過這間 Google 店家,就報錯
        if (request.googlePlaceId() != null && repository.existsByUserIdAndGooglePlaceId(userId, request.googlePlaceId())) 
        {
            throw new DuplicateException("重複收藏");
        }
        // 2. 建一筆「新的」資料(id 是 null),記下是誰收藏的,再把前端傳來的欄位放進去。
        //    getReferenceById:只需要使用者的 id 來建立關聯,不用真的查一次使用者資料
        FavoriteRestaurant restaurant = new FavoriteRestaurant();
        restaurant.setUser(userRepository.getReferenceById(userId));
        restaurant.setGooglePlaceId(request.googlePlaceId());
        copyFields(request, restaurant);
        return repository.save(restaurant);
    }

    // 修改:googlePlaceId 不讓改(它代表「這筆是從哪間 Google 店家收藏的」)
    public FavoriteRestaurant update(Long userId, Long id, FavoriteRequest request) 
    {
        FavoriteRestaurant existingRestaurant = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("找不到這間餐廳,可能已經被刪除了"));
        copyFields(request, existingRestaurant);
        return repository.save(existingRestaurant);
    }

    public void deleteById(Long userId, Long id)
    {
        FavoriteRestaurant existingRestaurant = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("找不到這間餐廳,可能已經被刪除了"));
        repository.delete(existingRestaurant);
    }

    // 把前端可以改的欄位,從 request 複製到資料表的物件上(新增、修改共用)
    private void copyFields(FavoriteRequest request, FavoriteRestaurant restaurant)
    {
        restaurant.setName(request.name());
        restaurant.setAddress(request.address());
        restaurant.setCategory(request.category());
        restaurant.setPriceLevel(request.priceLevel());
        restaurant.setMapsUrl(request.mapsUrl());
        restaurant.setNote(request.note());
    }
}
