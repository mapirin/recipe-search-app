package com.example.recipe.repository;

import com.example.recipe.entity.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RecipeRepository extends JpaRepository<Recipe, Long>, JpaSpecificationExecutor<Recipe> {

    @Query("""
            SELECT COUNT(r) FROM Recipe r
            WHERE (:keyword IS NULL OR r.title = :keyword)
              AND (:categoryId IS NULL OR r.category.categoryId = :categoryId)
            """)
    long countByKeywordAndCategory(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId);

    @Query("""
            SELECT DISTINCT r FROM Recipe r
            JOIN r.ingredients i
            WHERE i.name IN :ingredients
            GROUP BY r
            HAVING COUNT(DISTINCT i.name) = :count
            """)
    Page<Recipe> findByAllIngredients(
            @Param("ingredients") java.util.List<String> ingredients,
            @Param("count") long count,
            Pageable pageable);
}
