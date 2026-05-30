package com.example.recipe.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FavoriteRequest {

    @NotNull
    private Long recipeId;

    @NotBlank
    private String sessionId;
}
