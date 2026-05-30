package com.example.recipe.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "difficulties")
@Getter
@NoArgsConstructor
public class Difficulty {

    @Id
    @Column(name = "difficulty_id")
    private Long difficultyId;

    @Column(name = "name", nullable = false, length = 50)
    private String name;
}
