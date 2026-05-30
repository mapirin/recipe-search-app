package com.example.recipe.dto;

import com.example.recipe.entity.Recipe;
import lombok.Getter;

@Getter
public class RecipeSummaryDto {

    private final Long recipeId;
    private final String title;
    private final String imageUrl;
    private final String categoryName;
    private final String difficultyName;
    private final Integer durationMin;

    public RecipeSummaryDto(Recipe recipe) {
        this.recipeId = recipe.getRecipeId();
        this.title = recipe.getTitle();
        this.imageUrl = recipe.getImageUrl();
        this.categoryName = recipe.getCategory().getName();
        this.difficultyName = recipe.getDifficulty().getName();
        this.durationMin = recipe.getDurationMin();
    }
}
