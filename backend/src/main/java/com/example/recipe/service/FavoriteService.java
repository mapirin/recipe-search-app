package com.example.recipe.service;

import com.example.recipe.dto.FavoriteDto;
import com.example.recipe.dto.FavoriteRequest;
import com.example.recipe.entity.Favorite;
import com.example.recipe.entity.Recipe;
import com.example.recipe.exception.RecipeNotFoundException;
import com.example.recipe.repository.FavoriteRepository;
import com.example.recipe.repository.RecipeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final RecipeRepository recipeRepository;

    @Transactional(readOnly = true)
    public List<FavoriteDto> getFavorites(String sessionId) {
        return favoriteRepository.findByUserSession(sessionId).stream()
                .map(FavoriteDto::new)
                .toList();
    }

    @Transactional
    public FavoriteDto addFavorite(FavoriteRequest req) {
        if (favoriteRepository.existsByRecipe_RecipeIdAndUserSession(
                req.getRecipeId(), req.getSessionId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already favorited");
        }

        Recipe recipe = recipeRepository.findById(req.getRecipeId())
                .orElseThrow(() -> new RecipeNotFoundException(req.getRecipeId()));

        Favorite favorite = new Favorite(recipe, req.getSessionId());
        return new FavoriteDto(favoriteRepository.save(favorite));
    }

    @Transactional
    public void removeFavorite(Long favoriteId) {
        if (!favoriteRepository.existsById(favoriteId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Favorite not found");
        }
        favoriteRepository.deleteById(favoriteId);
    }
}
