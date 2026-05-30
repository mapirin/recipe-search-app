package com.example.recipe.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.recipe.dto.FavoriteDto;
import com.example.recipe.dto.FavoriteRequest;
import com.example.recipe.entity.Category;
import com.example.recipe.entity.Difficulty;
import com.example.recipe.entity.Favorite;
import com.example.recipe.entity.Recipe;
import com.example.recipe.repository.FavoriteRepository;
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
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private FavoriteRepository favoriteRepository;
    @Mock
    private RecipeRepository recipeRepository;

    @InjectMocks
    private FavoriteService favoriteService;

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
    @DisplayName("セッションIDに紐づくお気に入り一覧を取得できる")
    void getFavorites_returnsUserFavorites() {
        Favorite fav = new Favorite(sampleRecipe, "session-001");
        when(favoriteRepository.findByUserSession("session-001")).thenReturn(List.of(fav));

        List<FavoriteDto> result = favoriteService.getFavorites("session-001");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRecipe().getTitle()).isEqualTo("唐揚げ");
    }

    @Test
    @DisplayName("お気に入りを正常に追加できる")
    void addFavorite_success() {
        FavoriteRequest req = new FavoriteRequest();
        req.setRecipeId(1L);
        req.setSessionId("session-001");

        when(favoriteRepository.existsByRecipe_RecipeIdAndUserSession(1L, "session-001"))
                .thenReturn(false);
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(sampleRecipe));
        Favorite saved = new Favorite(sampleRecipe, "session-001");
        ReflectionTestUtils.setField(saved, "favoriteId", 10L);
        when(favoriteRepository.save(any(Favorite.class))).thenReturn(saved);

        FavoriteDto result = favoriteService.addFavorite(req);

        assertThat(result.getFavoriteId()).isEqualTo(10L);
        assertThat(result.getRecipe().getTitle()).isEqualTo("唐揚げ");
    }

    @Test
    @DisplayName("すでにお気に入り登録済みの場合はCONFLICTをスロー")
    void addFavorite_throwsConflict_whenAlreadyExists() {
        FavoriteRequest req = new FavoriteRequest();
        req.setRecipeId(1L);
        req.setSessionId("session-001");

        when(favoriteRepository.existsByRecipe_RecipeIdAndUserSession(1L, "session-001"))
                .thenReturn(true);

        assertThatThrownBy(() -> favoriteService.addFavorite(req))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    @DisplayName("お気に入りを正常に削除できる")
    void removeFavorite_success() {
        when(favoriteRepository.existsById(1L)).thenReturn(true);

        favoriteService.removeFavorite(1L);

        verify(favoriteRepository).deleteById(1L);
    }

    @Test
    @DisplayName("存在しないお気に入りIDの削除はNOT_FOUNDをスロー")
    void removeFavorite_throwsNotFound_whenNotExist() {
        when(favoriteRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> favoriteService.removeFavorite(999L))
                .isInstanceOf(ResponseStatusException.class);
    }
}
