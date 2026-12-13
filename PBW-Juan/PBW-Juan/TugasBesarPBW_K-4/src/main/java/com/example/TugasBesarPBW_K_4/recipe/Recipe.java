package com.example.TugasBesarPBW_K_4.recipe;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {
    private Integer id;
    private String username;
    private String title;
    private String description;
    private String instructions;
    private String photoPath;
    private LocalDateTime createdAt;

    private List<Integer> categoryIds = new ArrayList<>();
    private List<String> categoryNames = new ArrayList<>();
}
