package com.example.demo.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.NearbyPlace;
import com.example.demo.dto.UsageInfo;
import com.example.demo.service.NearbySearchService;

@RestController
@RequestMapping("/api/nearby")
public class NearbyController
{
    private final NearbySearchService service;

    public NearbyController(NearbySearchService service)
    {
        this.service = service;
    }

    // 例:GET /api/nearby?lat=25.033&lng=121.565&radius=2000
    // 關鍵字搜尋:GET /api/nearby?lat=25.033&lng=121.565&radius=2000&keyword=火鍋(keyword 可以不填)
    @GetMapping
    public List<NearbyPlace> searchNearby(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "2000") int radius,
            @RequestParam(required = false) String keyword)
    {
        return service.search(CurrentUser.id(jwt), lat, lng, radius, keyword);
    }

    // GET /api/nearby/usage:今天、這個月已經搜尋幾次
    @GetMapping("/usage")
    public UsageInfo getUsage(@AuthenticationPrincipal Jwt jwt)
    {
        return service.getUsage(CurrentUser.id(jwt));
    }
}
