package com.example.demo.service;

import org.springframework.stereotype.Service;
import com.example.demo.dto.FavoriteRequest;
import com.example.demo.entity.FavoriteRestaurant;
import com.example.demo.exception.DuplicateException;
import com.example.demo.exception.NotFoundException;

import java.util.*;

import com.example.demo.repository.FavoriteRestaurantRepository;

@Service
public class FavoriteRestaurantService 
{
    private final FavoriteRestaurantRepository repository;

    public FavoriteRestaurantService(FavoriteRestaurantRepository repository) 
    {
        this.repository = repository;
    }

    public List<FavoriteRestaurant> findAll() 
    {
        return repository.findAll();
    }

    public FavoriteRestaurant save(FavoriteRequest request) {
        // 1. 如果 googlePlaceId 已經存在,就報錯
        if (request.googlePlaceId() != null && repository.existsByGooglePlaceId(request.googlePlaceId())) 
            {
            throw new DuplicateException("重複收藏");
            }
        // 2. 建一筆「新的」資料(id 是 null),再把前端傳來的欄位放進去。
        //    id 由資料庫產生,所以一定是新增,不會蓋掉舊資料
        FavoriteRestaurant restaurant = new FavoriteRestaurant();
        restaurant.setGooglePlaceId(request.googlePlaceId());
        copyFields(request, restaurant);
        return repository.save(restaurant);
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

    public void deleteById(Long id)
    {
        // 找不到這筆就回 404,不然刪不存在的資料也會顯示成功
        if (!repository.existsById(id))
        {
            throw new NotFoundException("找不到這間餐廳,可能已經被刪除了");
        }
        repository.deleteById(id);
    }

    // 修改:googlePlaceId 不讓改(它代表「這筆是從哪間 Google 店家收藏的」)
    public FavoriteRestaurant update(Long id, FavoriteRequest request) 
    {
        FavoriteRestaurant existingRestaurant = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("找不到這間餐廳,可能已經被刪除了"));
        copyFields(request, existingRestaurant);
        return repository.save(existingRestaurant);
    }

    public FavoriteRestaurant findById(Long id)
    {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("找不到這間餐廳"));
    }

}
