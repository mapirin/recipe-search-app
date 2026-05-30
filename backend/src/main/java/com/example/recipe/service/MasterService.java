package com.example.recipe.service;

import com.example.recipe.dto.MasterItemDto;
import com.example.recipe.repository.CategoryRepository;
import com.example.recipe.repository.DifficultyRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MasterService {

    private final CategoryRepository categoryRepository;
    private final DifficultyRepository difficultyRepository;

    @Transactional(readOnly = true)
    public List<MasterItemDto> getCategories() {
        return categoryRepository.findAll().stream()
                .map(c -> new MasterItemDto(c.getCategoryId(), c.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MasterItemDto> getDifficulties() {
        return difficultyRepository.findAll().stream()
                .map(d -> new MasterItemDto(d.getDifficultyId(), d.getName()))
                .toList();
    }
}
