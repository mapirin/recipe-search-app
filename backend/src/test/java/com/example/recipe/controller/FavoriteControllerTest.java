package com.example.recipe.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.recipe.dto.FavoriteDto;
import com.example.recipe.dto.FavoriteRequest;
import com.example.recipe.dto.RecipeSummaryDto;
import com.example.recipe.entity.Category;
import com.example.recipe.entity.Difficulty;
import com.example.recipe.entity.Favorite;
import com.example.recipe.entity.Recipe;
import com.example.recipe.exception.GlobalExceptionHandler;
import com.example.recipe.service.FavoriteService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(FavoriteController.class)
@Import(GlobalExceptionHandler.class)
class FavoriteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FavoriteService favoriteService;

    private FavoriteDto sampleFavoriteDto;

    @BeforeEach
    void setUp() {
        Category category = new Category();
        ReflectionTestUtils.setField(category, "categoryId", 1L);
        ReflectionTestUtils.setField(category, "name", "和食");

        Difficulty difficulty = new Difficulty();
        ReflectionTestUtils.setField(difficulty, "difficultyId", 1L);
        ReflectionTestUtils.setField(difficulty, "name", "初級");

        Recipe recipe = new Recipe();
        ReflectionTestUtils.setField(recipe, "recipeId", 1L);
        recipe.setTitle("唐揚げ");
        recipe.setCategory(category);
        recipe.setDifficulty(difficulty);
        recipe.setDurationMin(30);

        Favorite favorite = new Favorite(recipe, "session-001");
        ReflectionTestUtils.setField(favorite, "favoriteId", 10L);
        sampleFavoriteDto = new FavoriteDto(favorite);
    }

    @Test
    @DisplayName("GET /api/favorites - お気に入り一覧を200で返す")
    void getFavorites_returns200() throws Exception {
        when(favoriteService.getFavorites("session-001")).thenReturn(List.of(sampleFavoriteDto));

        mockMvc.perform(get("/api/favorites").param("sessionId", "session-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].favoriteId").value(10));
    }

    @Test
    @DisplayName("POST /api/favorites - 正常登録で201を返す")
    void addFavorite_returns201() throws Exception {
        FavoriteRequest req = new FavoriteRequest();
        req.setRecipeId(1L);
        req.setSessionId("session-001");

        when(favoriteService.addFavorite(any(FavoriteRequest.class))).thenReturn(sampleFavoriteDto);

        mockMvc.perform(post("/api/favorites")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.favoriteId").value(10));
    }

    @Test
    @DisplayName("DELETE /api/favorites/{id} - 正常削除で204を返す")
    void removeFavorite_returns204() throws Exception {
        doNothing().when(favoriteService).removeFavorite(10L);

        mockMvc.perform(delete("/api/favorites/10"))
                .andExpect(status().isNoContent());
    }
}
