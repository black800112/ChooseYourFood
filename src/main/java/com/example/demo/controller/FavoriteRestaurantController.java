package com.example.demo.controller;

import java.util.*;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.FavoriteRestaurant;
import com.example.demo.service.FavoriteRestaurantService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;




@RestController
@RequestMapping ("/api/favorites")
public class FavoriteRestaurantController 
{
    private final FavoriteRestaurantService service;

    public FavoriteRestaurantController(FavoriteRestaurantService favoriteRestaurantService) 
    {
        this.service = favoriteRestaurantService;
    }

    @GetMapping
    public List<FavoriteRestaurant> findAllFavoriteRestaurants() 
    {
        return service.findAll();
    }

    @PostMapping
    public FavoriteRestaurant create(@Valid @RequestBody FavoriteRestaurant restaurant) 
    {
        return service.save(restaurant);
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) 
    {
        service.deleteById(id);
    }

    @PutMapping("/{id}")
    public FavoriteRestaurant update(@PathVariable Long id, @Valid @RequestBody FavoriteRestaurant restaurant) 
    {
    return service.update(id, restaurant);
    }

    @GetMapping("/{id}")
    public FavoriteRestaurant findById(@PathVariable Long id) 
    {
        return service.findById(id);
    }

}
