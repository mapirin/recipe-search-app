package com.example.recipe.dto;

import com.example.recipe.entity.Favorite;
import lombok.Getter;

@Getter
public class FavoriteDto {

    private final Long favoriteId;
    private final RecipeSummaryDto recipe;

    public FavoriteDto(Favorite favorite) {
        this.favoriteId = favorite.getFavoriteId();
        this.recipe = new RecipeSummaryDto(favorite.getRecipe());
    }
}
