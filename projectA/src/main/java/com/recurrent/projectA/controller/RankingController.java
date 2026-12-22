
package com.recurrent.projectA.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.recurrent.projectA.dto.RankingDto;
import com.recurrent.projectA.service.RankingService;

import lombok.RequiredArgsConstructor;

/**
 * ランキング画面のController
 */
@Controller
@RequestMapping("/ranking")
@RequiredArgsConstructor
public class RankingController {

    // ランキング機能のService
    private final RankingService rankingService;

    /**
     * ランキング画面表示
     */

@GetMapping
public String showRanking(
        @RequestParam(defaultValue = "soup") String type,
        Model model) {

    // スープランキングを取得
    List<RankingDto> soupRankingList =
            rankingService.getSoupRanking();

    // 具材ランキングを取得
    List<RankingDto> ingredientRankingList =
            rankingService.getIngredientRanking();

    // ランキングの種類を画面に渡す
    model.addAttribute("rankingType", type);

    // スープランキングを画面に渡す
    model.addAttribute("soupRankingList", soupRankingList);

    // 具材ランキングを画面に渡す
    model.addAttribute("ingredientRankingList", ingredientRankingList);

    return "ranking";
}


}
