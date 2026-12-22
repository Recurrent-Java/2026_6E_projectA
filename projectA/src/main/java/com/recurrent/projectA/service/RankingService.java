
package com.recurrent.projectA.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.recurrent.projectA.dto.RankingDto;
import com.recurrent.projectA.repository.RankingRepository;

import lombok.RequiredArgsConstructor;

/**
 * ランキング機能のService
 */
@Service
@RequiredArgsConstructor
public class RankingService {

    // ランキング取得用Repository
    private final RankingRepository rankingRepository;

    /**
     * スープの累計注文数ランキングを取得
     *
     * @return スープランキング一覧
     */
    public List<RankingDto> getSoupRanking() {

        // Repositoryからランキングデータを取得
        List<Object[]> results = rankingRepository.findSoupRanking();

        // DTOを格納するリスト
        List<RankingDto> rankingList = new ArrayList<>();

        // SQLの取得結果を1件ずつDTOに変換
        for (Object[] row : results) {

            RankingDto dto = new RankingDto();

            // スープID
            dto.setSoupId((Integer) row[0]);

            // スープ名
            dto.setSoupName((String) row[1]);

            // 画像ファイル名
            dto.setImageFileName((String) row[2]);

            // 累計注文数
            dto.setOrderCount(((Number) row[3]).longValue());

            rankingList.add(dto);
        }

        return rankingList;
    }
    

/**
 * 具材の累計注文数量ランキングを取得
 */
public List<RankingDto> getIngredientRanking() {

    // Repositoryから具材ランキングを取得
    List<Object[]> results = rankingRepository.findIngredientRanking();

    // 画面表示用のリスト
    List<RankingDto> rankingList = new ArrayList<>();

    // SQLの取得結果をDTOに変換
    for (Object[] row : results) {

        RankingDto dto = new RankingDto();

        // 具材ID
        dto.setIngredientId(((Number) row[0]).intValue());

        // 具材名
        dto.setIngredientName((String) row[1]);

        // 画像ファイル名
        dto.setImageFileName((String) row[2]);

        // 累計注文数量
        dto.setOrderCount(((Number) row[3]).longValue());

        rankingList.add(dto);
    }

    return rankingList;
}

}
