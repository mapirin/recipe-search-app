package com.example.recipe.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.recipe.dto.PageResponse;
import com.example.recipe.dto.RecipeDetailDto;
import com.example.recipe.dto.RecipeSearchRequest;
import com.example.recipe.dto.RecipeSummaryDto;
import com.example.recipe.entity.Category;
import com.example.recipe.entity.Difficulty;
import com.example.recipe.entity.Recipe;
import com.example.recipe.exception.GlobalExceptionHandler;
import com.example.recipe.exception.RecipeNotFoundException;
import com.example.recipe.service.RecipeService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RecipeController.class)
@Import(GlobalExceptionHandler.class)
class RecipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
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
        ReflectionTestUtils.setField(sampleRecipe, "recipeId", 1L);
        sampleRecipe.setTitle("唐揚げ");
        sampleRecipe.setCategory(category);
        sampleRecipe.setDifficulty(difficulty);
        sampleRecipe.setDurationMin(30);
    }

    @Test
    @DisplayName("GET /api/recipes/search - キーワード検索で200を返す")
    void search_returns200() throws Exception {
        PageResponse<RecipeSummaryDto> response =
                new PageResponse<>(new PageImpl<>(List.of(new RecipeSummaryDto(sampleRecipe))));
        when(recipeService.search(any(RecipeSearchRequest.class))).thenReturn(response);

        mockMvc.perform(get("/api/recipes/search").param("keyword", "唐揚げ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("唐揚げ"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/recipes/{id} - 正常なIDで200を返す")
    void getDetail_returns200() throws Exception {
        when(recipeService.getDetail(1L)).thenReturn(new RecipeDetailDto(sampleRecipe));

        mockMvc.perform(get("/api/recipes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("唐揚げ"))
                .andExpect(jsonPath("$.categoryName").value("和食"));
    }

    @Test
    @DisplayName("GET /api/recipes/{id} - 存在しないIDで404を返す")
    void getDetail_returns404_whenNotFound() throws Exception {
        when(recipeService.getDetail(999L)).thenThrow(new RecipeNotFoundException(999L));

        mockMvc.perform(get("/api/recipes/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
