package com.recurrent.projectA.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class AllergyCheckResultDto {
    // "UNREGISTERED"（未登録）, "MATCHED"（一致あり）, "NONE"（問題なし・モーダル不要）
    private String status;

    // 一致した料理ごとの情報リスト
    private List<MatchedDishDto> matchedDishes = new ArrayList<>();

    @Data
    public static class MatchedDishDto {
        private String dishTitle; // 例: "麻辣スープ（小辛）"
        private List<String> matchedItems = new ArrayList<>(); // 例: ["豚肉", "中華麺"]
    }
}
