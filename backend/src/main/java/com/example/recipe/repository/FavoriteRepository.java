package com.example.recipe.repository;

import com.example.recipe.entity.Favorite;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByUserSession(String userSession);

    Optional<Favorite> findByRecipe_RecipeIdAndUserSession(Long recipeId, String userSession);

    boolean existsByRecipe_RecipeIdAndUserSession(Long recipeId, String userSession);
}
