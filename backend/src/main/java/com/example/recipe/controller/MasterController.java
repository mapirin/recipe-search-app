package com.example.recipe.controller;

import com.example.recipe.dto.MasterItemDto;
import com.example.recipe.service.MasterService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/master")
@RequiredArgsConstructor
public class MasterController {

    private final MasterService masterService;

    @GetMapping("/categories")
    public ResponseEntity<List<MasterItemDto>> getCategories() {
        return ResponseEntity.ok(masterService.getCategories());
    }

    @GetMapping("/difficulties")
    public ResponseEntity<List<MasterItemDto>> getDifficulties() {
        return ResponseEntity.ok(masterService.getDifficulties());
    }
}
