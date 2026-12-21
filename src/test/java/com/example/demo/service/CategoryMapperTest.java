package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CategoryMapperTest
{
    @Test
    void mapsGoogleTypesToEverydayCategories()
    {
        assertEquals("火鍋", CategoryMapper.toCategory("hot_pot_restaurant", "火鍋店"));
        assertEquals("燒烤", CategoryMapper.toCategory("korean_barbecue_restaurant", "韓式烤肉"));
        assertEquals("日式", CategoryMapper.toCategory("ramen_restaurant", "拉麵店"));
        assertEquals("泰式", CategoryMapper.toCategory("thai_restaurant", "泰式餐廳"));
        assertEquals("中式", CategoryMapper.toCategory("chinese_restaurant", "中式餐廳"));
        assertEquals("台式", CategoryMapper.toCategory("taiwanese_restaurant", "台式餐廳"));
        assertEquals("吃到飽", CategoryMapper.toCategory("buffet_restaurant", "自助餐廳"));
        assertEquals("甜點", CategoryMapper.toCategory("bakery", "麵包店"));
        assertEquals("義式", CategoryMapper.toCategory("pizza_restaurant", "披薩餐廳"));
        assertEquals("咖啡茶飲", CategoryMapper.toCategory("cafe", "咖啡館"));
        assertEquals("小吃店", CategoryMapper.toCategory("meal_takeaway", "外賣餐廳"));
        assertEquals("麵食", CategoryMapper.toCategory("noodle_shop", "中式麵館"));
        assertEquals("早午餐", CategoryMapper.toCategory("breakfast_restaurant", "早餐店"));
        // 英文類型比不到時,改用中文名稱
        assertEquals("小吃店", CategoryMapper.toCategory("restaurant", "小吃店"));
        assertEquals("中式", CategoryMapper.toCategory("restaurant", "茶餐廳"));
        // 都比不到就是「其他」
        assertEquals("其他", CategoryMapper.toCategory("restaurant", "餐廳"));
        assertEquals("其他", CategoryMapper.toCategory(null, null));
    }
}
