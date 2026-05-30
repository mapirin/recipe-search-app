package com.example.recipe.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.recipe.client.ClaudeApiClient;
import com.example.recipe.dto.PageResponse;
import com.example.recipe.dto.RecipeDetailDto;
import com.example.recipe.dto.RecipeSearchRequest;
import com.example.recipe.dto.RecipeSummaryDto;
import com.example.recipe.entity.Category;
import com.example.recipe.entity.Difficulty;
import com.example.recipe.entity.Recipe;
import com.example.recipe.exception.RecipeNotFoundException;
import com.example.recipe.repository.CategoryRepository;
import com.example.recipe.repository.DifficultyRepository;
import com.example.recipe.repository.RecipeRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private DifficultyRepository difficultyRepository;
    @Mock
    private ClaudeApiClient claudeApiClient;

    @InjectMocks
    private RecipeService recipeService;

    private Recipe sampleRecipe;

    @BeforeEach
    void setUp() {
        Category category = new Category();
        ReflectionTestUtils.setField(category, "categoryId", 1L);
        ReflectionTestUtils.setField(category, "name", "和食");

        Difficulty difficulty = new Difficulty();
        ReflectionTestUtils.setField(difficulty, "difficultyId", 1L);
        ReflectionTestUtils.setField(difficulty, "name", "初級");

        sampleRecipe = new Recipe();
        sampleRecipe.setTitle("唐揚げ");
        sampleRecipe.setCategory(category);
        sampleRecipe.setDifficulty(difficulty);
        sampleRecipe.setDurationMin(30);
    }

    @Test
    @DisplayName("DBに十分な件数がある場合はClaude APIを呼ばない")
    void search_doesNotCallClaude_whenEnoughResults() {
        RecipeSearchRequest req = new RecipeSearchRequest();
        req.setKeyword("唐揚げ");
        req.setPage(0);

        when(recipeRepository.count(any(Specification.class))).thenReturn(10L);
        when(recipeRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sampleRecipe)));

        PageResponse<RecipeSummaryDto> result = recipeService.search(req);

        assertThat(result.getContent()).hasSize(1);
        verify(claudeApiClient, never()).generateRecipes(any(), anyList(), any());
    }

    @Test
    @DisplayName("DBの件数が閾値未満の場合はClaude APIを呼んで生成する")
    void search_callsClaude_whenInsufficientResults() {
        RecipeSearchRequest req = new RecipeSearchRequest();
        req.setKeyword("唐揚げ");
        req.setPage(0);

        when(recipeRepository.count(any(Specification.class))).thenReturn(2L);
        when(claudeApiClient.generateRecipes(any(), anyList(), any())).thenReturn(List.of());
        when(recipeRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(Page.empty());

        recipeService.search(req);

        verify(claudeApiClient, times(1)).generateRecipes(any(), anyList(), any());
    }

    @Test
    @DisplayName("2ページ目以降はClaude APIを呼ばない")
    void search_doesNotCallClaude_onSecondPage() {
        RecipeSearchRequest req = new RecipeSearchRequest();
        req.setKeyword("唐揚げ");
        req.setPage(1);

        when(recipeRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(Page.empty());

        recipeService.search(req);

        verify(claudeApiClient, never()).generateRecipes(any(), anyList(), any());
    }

    @Test
    @DisplayName("検索条件が空の場合は空ページを返す")
    void search_returnsEmpty_whenNoConditions() {
        RecipeSearchRequest req = new RecipeSearchRequest();

        PageResponse<RecipeSummaryDto> result = recipeService.search(req);

        assertThat(result.getContent()).isEmpty();
        verify(recipeRepository, never()).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    @DisplayName("レシピ詳細を正常に取得できる")
    void getDetail_returnsDetail_whenFound() {
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(sampleRecipe));

        RecipeDetailDto result = recipeService.getDetail(1L);

        assertThat(result.getTitle()).isEqualTo("唐揚げ");
        assertThat(result.getCategoryName()).isEqualTo("和食");
    }

    @Test
    @DisplayName("存在しないレシピIDの場合はRecipeNotFoundExceptionをスロー")
    void getDetail_throwsNotFound_whenNotExist() {
        when(recipeRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> recipeService.getDetail(999L))
                .isInstanceOf(RecipeNotFoundException.class);
    }
}
