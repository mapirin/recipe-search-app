package com.example.recipe.service;

import com.example.recipe.client.ClaudeApiClient;
import com.example.recipe.client.RecipeData;
import com.example.recipe.dto.PageResponse;
import com.example.recipe.dto.RecipeDetailDto;
import com.example.recipe.dto.RecipeSearchRequest;
import com.example.recipe.dto.RecipeSummaryDto;
import com.example.recipe.entity.Category;
import com.example.recipe.entity.Difficulty;
import com.example.recipe.entity.Recipe;
import com.example.recipe.entity.RecipeIngredient;
import com.example.recipe.entity.RecipeStep;
import com.example.recipe.exception.RecipeNotFoundException;
import com.example.recipe.repository.CategoryRepository;
import com.example.recipe.repository.DifficultyRepository;
import com.example.recipe.repository.RecipeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecipeService {

    private static final int GENERATION_THRESHOLD = 5;

    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;
    private final DifficultyRepository difficultyRepository;
    private final ClaudeApiClient claudeApiClient;

    @Transactional(readOnly = true)
    public PageResponse<RecipeSummaryDto> search(RecipeSearchRequest req) {
        Pageable pageable = PageRequest.of(
                req.getPage(), req.getSize(),
                Sort.by(Sort.Direction.DESC, "createdAt"));

        // 検索条件が最低1つは必要
        if (isEmptyRequest(req)) {
            return new PageResponse<>(Page.empty(pageable));
        }

        // ページ0のときだけ、件数不足なら Claude に生成依頼
        if (req.getPage() == 0) {
            long count = recipeRepository.count(RecipeSpecification.build(req));
            if (count < GENERATION_THRESHOLD) {
                generateAndSave(req);
            }
        }

        Page<Recipe> page = recipeRepository.findAll(RecipeSpecification.build(req), pageable);
        return new PageResponse<>(page.map(RecipeSummaryDto::new));
    }

    @Transactional(readOnly = true)
    public RecipeDetailDto getDetail(Long recipeId) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new RecipeNotFoundException(recipeId));
        return new RecipeDetailDto(recipe);
    }

    @Transactional
    public void generateAndSave(RecipeSearchRequest req) {
        List<RecipeData> generated = claudeApiClient.generateRecipes(
                req.getKeyword(), req.getIngredients(), req.getCategoryId());

        generated.forEach(data -> {
            try {
                Recipe recipe = toEntity(data);
                recipeRepository.save(recipe);
            } catch (Exception e) {
                log.warn("Failed to save generated recipe: {}", data.getTitle(), e);
            }
        });
    }

    private Recipe toEntity(RecipeData data) {
        Category category = categoryRepository.findById(
                data.getCategoryId() != null ? data.getCategoryId() : 5L)
                .orElseThrow();
        Difficulty difficulty = difficultyRepository.findById(
                data.getDifficultyId() != null ? data.getDifficultyId() : 1L)
                .orElseThrow();

        Recipe recipe = new Recipe();
        recipe.setTitle(data.getTitle());
        recipe.setCategory(category);
        recipe.setDifficulty(difficulty);
        recipe.setDurationMin(data.getDurationMin() != null ? data.getDurationMin() : 30);
        recipe.setDescription(data.getDescription());

        if (data.getIngredients() != null) {
            data.getIngredients().forEach(i ->
                    recipe.addIngredient(new RecipeIngredient(i.getName(), i.getAmount())));
        }
        if (data.getSteps() != null) {
            data.getSteps().forEach(s ->
                    recipe.addStep(new RecipeStep(s.getStepOrder(), s.getDescription())));
        }

        return recipe;
    }

    private boolean isEmptyRequest(RecipeSearchRequest req) {
        return (req.getKeyword() == null || req.getKeyword().isBlank())
                && req.getIngredients().isEmpty()
                && req.getCategoryId() == null;
    }
}
