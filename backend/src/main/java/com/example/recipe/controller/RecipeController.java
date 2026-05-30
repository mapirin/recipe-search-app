package com.example.recipe.controller;

import com.example.recipe.dto.PageResponse;
import com.example.recipe.dto.RecipeDetailDto;
import com.example.recipe.dto.RecipeSearchRequest;
import com.example.recipe.dto.RecipeSummaryDto;
import com.example.recipe.service.RecipeService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    @GetMapping("/search")
    public ResponseEntity<PageResponse<RecipeSummaryDto>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) List<String> ingredients,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer maxDuration,
            @RequestParam(required = false) Long difficultyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        RecipeSearchRequest req = new RecipeSearchRequest();
        req.setKeyword(keyword);
        if (ingredients != null) {
            req.setIngredients(ingredients);
        }
        req.setCategoryId(categoryId);
        req.setMaxDuration(maxDuration);
        req.setDifficultyId(difficultyId);
        req.setPage(page);
        req.setSize(size);

        return ResponseEntity.ok(recipeService.search(req));
    }

    @GetMapping("/{recipeId}")
    public ResponseEntity<RecipeDetailDto> getDetail(@PathVariable Long recipeId) {
        return ResponseEntity.ok(recipeService.getDetail(recipeId));
    }
}
