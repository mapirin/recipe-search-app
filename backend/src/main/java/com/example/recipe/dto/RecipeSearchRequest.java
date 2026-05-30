package com.example.recipe.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.Collections;
import java.util.List;
import lombok.Data;

@Data
public class RecipeSearchRequest {

    private String keyword;

    private List<String> ingredients = Collections.emptyList();

    private Long categoryId;

    private Integer maxDuration;

    private Long difficultyId;

    @Min(0)
    private int page = 0;

    @Min(1)
    @Max(10)
    private int size = 10;
}
