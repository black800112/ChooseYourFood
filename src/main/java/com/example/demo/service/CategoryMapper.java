package com.example.demo.service;

import java.util.List;
import java.util.Locale;

// 把 Google 很細的類型(例如 korean_barbecue_restaurant、「台式餐廳」)
// 整理成一般人常用的類別(例如 燒烤、台式)
public final class CategoryMapper
{
    // 一條規則 = 類別名稱 + 關鍵字(英文是比對 Google 的類型代碼,中文是比對 Google 的中文類型名稱)
    private record Rule(String category, List<String> keywords)
    {
    }

    // 由上往下比對,先符合的先用。順序有意義:
    // 例如「火鍋」「燒烤」要排在「韓式」「中式」前面,韓式烤肉才會歸在燒烤;
    // 「甜點」要排在「麵食」前面,麵包店才不會因為有「麵」字被當成麵食
    private static final List<Rule> RULES = List.of(
            new Rule("火鍋", List.of("hot_pot", "shabu", "火鍋", "鍋物", "麻辣鍋")),
            new Rule("燒烤", List.of("barbecue", "bbq", "yakiniku", "yakitori", "grill", "churrascaria", "燒烤", "燒肉", "烤肉")),
            new Rule("吃到飽", List.of("buffet", "吃到飽", "自助餐")),
            new Rule("素食", List.of("vegetarian", "vegan", "素食")),
            new Rule("早午餐", List.of("breakfast", "brunch", "bagel", "sandwich", "早餐", "早午餐")),
            new Rule("甜點", List.of("dessert", "bakery", "ice_cream", "donut", "confectionery", "chocolate", "cake", "acai", "candy", "甜點", "麵包", "烘焙", "蛋糕", "冰")),
            new Rule("日式", List.of("japanese", "ramen", "sushi", "izakaya", "udon", "soba", "tonkatsu", "donburi", "tempura", "teppanyaki", "日式", "日本", "拉麵", "壽司", "居酒屋", "丼")),
            new Rule("韓式", List.of("korean", "韓式", "韓國")),
            new Rule("泰式", List.of("thai", "泰式", "泰國")),
            new Rule("越式", List.of("vietnamese", "pho", "越南", "越式")),
            new Rule("東南亞", List.of("indonesian", "malaysian", "singaporean", "filipino", "burmese", "印尼", "馬來", "新加坡", "南洋")),
            new Rule("印度", List.of("indian", "nepalese", "印度")),
            new Rule("麵食", List.of("noodle", "dumpling", "麵", "餃")),
            new Rule("台式", List.of("taiwanese", "台式", "台灣")),
            new Rule("中式", List.of("chinese", "cantonese", "sichuan", "hunan", "dim_sum", "shanghai", "beijing", "中式", "中國", "港式", "粵", "川", "茶餐廳")),
            new Rule("小吃店", List.of("food_stall", "snack", "street_food", "meal_takeaway", "food_court", "小吃", "外賣", "外帶")),
            new Rule("速食", List.of("fast_food", "hamburger", "速食", "漢堡")),
            new Rule("義式", List.of("italian", "pizza", "pasta", "義式", "義大利", "披薩")),
            new Rule("美式", List.of("american", "diner", "steak", "美式", "牛排")),
            new Rule("異國料理", List.of("french", "spanish", "greek", "mediterranean", "european", "german", "british", "australian", "brazilian", "mexican", "middle_eastern", "turkish", "lebanese", "african",
                    "法式", "法國", "西班牙", "地中海", "墨西哥", "異國", "澳大利亞")),
            new Rule("海鮮", List.of("seafood", "海鮮")),
            new Rule("咖啡茶飲", List.of("cafe", "coffee", "tea", "juice", "bubble", "咖啡", "茶", "飲料", "果汁")),
            new Rule("酒吧", List.of("bar", "pub", "wine", "beer", "酒吧", "酒館")));

    // 店名規則:店名裡的字最能看出賣什麼(例如「吳姳麵館」),所以最先比對。
    // Google 的類型有時候標錯(例如把麵館標成海鮮餐廳),用店名可以修正。
    // 這裡只放「意思很明確」的詞,避免像「川」「茶」這種單一個字誤判
    private static final List<Rule> NAME_RULES = List.of(
            new Rule("早午餐", List.of("早午餐", "早餐", "三明治", "豆漿", "蛋餅")),
            new Rule("火鍋", List.of("火鍋", "鍋物", "麻辣鍋", "臭臭鍋", "涮涮鍋", "羊肉爐", "薑母鴨")),
            new Rule("燒烤", List.of("燒肉", "燒烤", "烤肉", "串燒", "碳烤", "炭烤")),
            new Rule("吃到飽", List.of("吃到飽", "自助餐")),
            new Rule("素食", List.of("素食", "蔬食")),
            new Rule("甜點", List.of("甜點", "蛋糕", "豆花", "剉冰", "蒟蒻")),
            new Rule("日式", List.of("拉麵", "壽司", "居酒屋", "丼", "日式")),
            new Rule("韓式", List.of("韓式", "韓國")),
            new Rule("泰式", List.of("泰式", "泰國")),
            new Rule("越式", List.of("越式", "越南")),
            new Rule("麵食", List.of("麵館", "麵店", "牛肉麵", "麵線", "炒麵", "水餃", "餃子", "鍋貼")),
            new Rule("小吃店", List.of("小吃", "滷味", "菜頭滷", "肉焿", "肉羹", "滷肉飯", "魯肉飯", "焢肉飯", "爌肉飯",
                    "油飯", "炒飯", "便當", "水煎包", "蔥油餅", "大腸")),
            new Rule("速食", List.of("麥當勞", "肯德基", "摩斯", "漢堡")),
            new Rule("義式", List.of("義大利麵", "披薩")),
            new Rule("美式", List.of("牛排")),
            new Rule("海鮮", List.of("海鮮", "海產", "鮮魚", "魚片")),
            new Rule("咖啡茶飲", List.of("咖啡", "茶飲", "手搖")));

    private CategoryMapper()
    {
    }

    // 比對順序:1. 店名 2. Google 英文類型代碼 3. Google 中文類型名稱;都比不到就是「其他」
    public static String toCategory(String storeName, String primaryType, String displayName)
    {
        String found = match(NAME_RULES, storeName);
        if (found == null)
        {
            found = toCategory(primaryType, displayName);
        }
        return found;
    }

    // 只用 Google 的類型比對(英文代碼比較準,先比;比不到再用中文類型名稱)
    public static String toCategory(String primaryType, String displayName)
    {
        String found = match(RULES, primaryType == null ? null : primaryType.toLowerCase(Locale.ROOT));
        if (found == null)
        {
            found = match(RULES, displayName);
        }
        return found != null ? found : "其他";
    }

    private static String match(List<Rule> rules, String text)
    {
        if (text == null || text.isBlank())
        {
            return null;
        }
        for (Rule rule : rules)
        {
            for (String keyword : rule.keywords())
            {
                if (text.contains(keyword))
                {
                    return rule.category();
                }
            }
        }
        return null;
    }
}
