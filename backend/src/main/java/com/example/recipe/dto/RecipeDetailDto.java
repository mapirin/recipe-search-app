package com.example.recipe.dto;

import com.example.recipe.entity.Recipe;
import com.example.recipe.entity.RecipeIngredient;
import com.example.recipe.entity.RecipeStep;
import java.util.List;
import lombok.Getter;

@Getter
public class RecipeDetailDto {

    private final Long recipeId;
    private final String title;
    private final String imageUrl;
    private final String categoryName;
    private final String difficultyName;
    private final Integer durationMin;
    private final String description;
    private final List<IngredientDto> ingredients;
    private final List<StepDto> steps;

    public RecipeDetailDto(Recipe recipe) {
        this.recipeId = recipe.getRecipeId();
        this.title = recipe.getTitle();
        this.imageUrl = recipe.getImageUrl();
        this.categoryName = recipe.getCategory().getName();
        this.difficultyName = recipe.getDifficulty().getName();
        this.durationMin = recipe.getDurationMin();
        this.description = recipe.getDescription();
        this.ingredients = recipe.getIngredients().stream()
                .map(IngredientDto::new)
                .toList();
        this.steps = recipe.getSteps().stream()
                .map(StepDto::new)
                .toList();
    }

    @Getter
    public static class IngredientDto {
        private final String name;
        private final String amount;

        public IngredientDto(RecipeIngredient ingredient) {
            this.name = ingredient.getName();
            this.amount = ingredient.getAmount();
        }
    }

    @Getter
    public static class StepDto {
        private final Integer stepOrder;
        private final String description;

        public StepDto(RecipeStep step) {
            this.stepOrder = step.getStepOrder();
            this.description = step.getDescription();
        }
    }
}
