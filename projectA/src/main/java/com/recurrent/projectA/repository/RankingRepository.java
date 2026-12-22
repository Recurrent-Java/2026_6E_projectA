
package com.recurrent.projectA.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.recurrent.projectA.entity.Soup;

/**
 * ランキング取得用Repository
 */
@Repository
public interface RankingRepository extends JpaRepository<Soup, Integer> {

    /**
     * スープの累計注文数ランキングを取得
     */
    @Query(value = """
        SELECT
            od.soup_id,
            od.soup_name,
            s.image_file_name,
            SUM(od.quantity) AS order_count
        FROM orders o
        INNER JOIN order_dishes od
            ON o.order_id = od.order_id
        LEFT JOIN soups s
            ON od.soup_id = s.soup_id
        WHERE o.order_status_id <> 5
        GROUP BY
            od.soup_id,
            od.soup_name,
            s.image_file_name
        ORDER BY order_count DESC
        """, nativeQuery = true)
    List<Object[]> findSoupRanking();
    

/**
 * 具材の累計注文数量ランキングを取得
 */
@Query(value = """
    SELECT
        odi.ingredient_id,
        odi.ingredient_name,
        i.image_file_name,
        SUM(odi.quantity) AS order_count
    FROM orders o
    INNER JOIN order_dishes od
        ON o.order_id = od.order_id
    INNER JOIN order_dish_ingredients odi
        ON od.order_dish_id = odi.order_dish_id
    LEFT JOIN ingredients i
        ON odi.ingredient_id = i.ingredient_id
    WHERE o.order_status_id <> 5
    GROUP BY
        odi.ingredient_id,
        odi.ingredient_name,
        i.image_file_name
    ORDER BY order_count DESC
    """, nativeQuery = true)
List<Object[]> findIngredientRanking();

}
