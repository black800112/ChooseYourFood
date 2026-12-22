package com.example.demo.service;

import org.springframework.stereotype.Service;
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

    public FavoriteRestaurant save(FavoriteRestaurant restaurant) {
        // 1. 如果 googlePlaceId 已經存在,就報錯
        if (restaurant.getGooglePlaceId() != null && repository.existsByGooglePlaceId(restaurant.getGooglePlaceId())) 
            {
            throw new DuplicateException("重複收藏");
            }
        // 2. 否則存進資料庫並回傳
        return repository.save(restaurant);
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

    public FavoriteRestaurant update(Long id, FavoriteRestaurant updatedRestaurant) 
    {
        Optional<FavoriteRestaurant> existingRestaurantOpt = repository.findById(id);
        if (existingRestaurantOpt.isPresent()) 
        {
            FavoriteRestaurant existingRestaurant = existingRestaurantOpt.get();
            existingRestaurant.setName(updatedRestaurant.getName());
            existingRestaurant.setAddress(updatedRestaurant.getAddress());
            existingRestaurant.setCategory(updatedRestaurant.getCategory());
            existingRestaurant.setPriceLevel(updatedRestaurant.getPriceLevel());
            existingRestaurant.setMapsUrl(updatedRestaurant.getMapsUrl());
            existingRestaurant.setNote(updatedRestaurant.getNote());

            return repository.save(existingRestaurant);
        } 
        else 
        {
            throw new NotFoundException("Restaurant not found with id: " + id);
        }
    }

    public FavoriteRestaurant findById(Long id)
    {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("找不到這間餐廳"));
    }

}
