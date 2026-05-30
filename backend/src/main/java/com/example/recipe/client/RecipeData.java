package com.example.recipe.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

/**
 * Claude APIから返されるレシピJSONのマッピング用DTO。
 */
@Data
public class RecipeData {

    private String title;

    @JsonProperty("category_id")
    private Long categoryId;

    @JsonProperty("difficulty_id")
    private Long difficultyId;

    @JsonProperty("duration_min")
    private Integer durationMin;

    private String description;

    private List<IngredientData> ingredients;

    private List<StepData> steps;

    @Data
    public static class IngredientData {
        private String name;
        private String amount;
    }

    @Data
    public static class StepData {
        @JsonProperty("step_order")
        private Integer stepOrder;
        private String description;
    }
}
