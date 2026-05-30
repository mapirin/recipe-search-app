package com.example.recipe.service;

import com.example.recipe.dto.RecipeSearchRequest;
import com.example.recipe.entity.Recipe;
import com.example.recipe.entity.RecipeIngredient;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class RecipeSpecification {

    private RecipeSpecification() {}

    public static Specification<Recipe> build(RecipeSearchRequest req) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (req.getKeyword() != null && !req.getKeyword().isBlank()) {
                predicates.add(cb.equal(root.get("title"), req.getKeyword()));
            }

            if (req.getCategoryId() != null) {
                predicates.add(cb.equal(
                        root.get("category").get("categoryId"), req.getCategoryId()));
            }

            if (req.getDifficultyId() != null) {
                predicates.add(cb.equal(
                        root.get("difficulty").get("difficultyId"), req.getDifficultyId()));
            }

            if (req.getMaxDuration() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("durationMin"), req.getMaxDuration()));
            }

            if (!req.getIngredients().isEmpty()) {
                Subquery<Long> sub = query.subquery(Long.class);
                Root<RecipeIngredient> ri = sub.from(RecipeIngredient.class);
                sub.select(cb.countDistinct(ri.get("name")))
                        .where(
                                cb.equal(ri.get("recipe"), root),
                                ri.get("name").in(req.getIngredients()));
                predicates.add(cb.equal(sub, (long) req.getIngredients().size()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
