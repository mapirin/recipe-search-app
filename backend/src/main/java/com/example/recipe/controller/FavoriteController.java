package com.example.recipe.controller;

import com.example.recipe.dto.FavoriteDto;
import com.example.recipe.dto.FavoriteRequest;
import com.example.recipe.service.FavoriteService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    public ResponseEntity<List<FavoriteDto>> getFavorites(@RequestParam String sessionId) {
        return ResponseEntity.ok(favoriteService.getFavorites(sessionId));
    }

    @PostMapping
    public ResponseEntity<FavoriteDto> addFavorite(@Valid @RequestBody FavoriteRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(favoriteService.addFavorite(req));
    }

    @DeleteMapping("/{favoriteId}")
    public ResponseEntity<Void> removeFavorite(@PathVariable Long favoriteId) {
        favoriteService.removeFavorite(favoriteId);
        return ResponseEntity.noContent().build();
    }
}
