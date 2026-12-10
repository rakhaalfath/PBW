package com.recipesharing.recipe;

import java.util.List;
import java.util.Optional;

public interface RecipeRepository {
    Integer save(Recipe recipe);
    void update(Recipe recipe);
    void deleteById(Integer id);
    Optional<Recipe> findById(Integer id);
    List<Recipe> findAllFiltered(String keyword, List<Integer> categoryIds, int limit, int offset);
    long countFiltered(String keyword, List<Integer> categoryIds);
    List<String> findPhotoPathsByUsername(String username);
    List<CategoryOption> findAllCategories();
}
