package com.example.TugasBesarPBW_K_4.recipe;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcRecipeRepository implements RecipeRepository{
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public Integer save(Recipe recipe){
        String sql = "INSERT INTO recipes (username, title, description, instructions, photo_path) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, recipe.getUsername());
            ps.setString(2, recipe.getTitle());
            ps.setString(3, recipe.getDescription());
            ps.setString(4, recipe.getInstructions());
            ps.setString(5, recipe.getPhotoPath());
            return ps;
        }, keyHolder);

        Integer newRecipeId = keyHolder.getKey().intValue();
        insertRecipeCategories(newRecipeId, recipe.getCategoryIds());
        return newRecipeId;
    }

    @Override
    public void update(Recipe recipe) {
        String sql = "UPDATE recipes SET title = ?, description = ?, instructions = ?, photo_path = ? WHERE id = ?";
        jdbcTemplate.update(sql,
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getInstructions(),
                recipe.getPhotoPath(),
                recipe.getId());

        jdbcTemplate.update("DELETE FROM recipe_categories WHERE recipe_id = ?", recipe.getId());
        insertRecipeCategories(recipe.getId(), recipe.getCategoryIds());
    }

    private void insertRecipeCategories(Integer recipeId, List<Integer> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) return;
        String sql = "INSERT INTO recipe_categories (recipe_id, category_id) VALUES (?, ?)";
        for (Integer catId : categoryIds) {
            jdbcTemplate.update(sql, recipeId, catId);
        }
    }

    @Override
    public void deleteById(Integer id) {
        jdbcTemplate.update("DELETE FROM recipes WHERE id = ?", id);
    }

    @Override
    public Optional<Recipe> findById(Integer id) {
        String sql = "SELECT * FROM recipes WHERE id = ?";
        List<Recipe> list = jdbcTemplate.query(sql, this::mapRowToRecipe, id);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Recipe recipe = list.get(0);
        populateCategories(recipe);
        return Optional.of(recipe);
    }

    @Override
    public List<Recipe> findAllFiltered(String keyword, List<Integer> categoryIds, int limit, int offset) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT r.* FROM recipes r ");

        if (categoryIds != null && !categoryIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(categoryIds.size(), "?"));
            sql.append("JOIN recipe_categories rc ON r.id = rc.recipe_id ");
            sql.append("WHERE rc.category_id IN (").append(placeholders).append(") ");
            params.addAll(categoryIds);

            if (keyword != null && !keyword.isBlank()) {
                sql.append("AND (r.title ILIKE ? OR r.description ILIKE ?) ");
                String pattern = "%" + keyword.trim() + "%";
                params.add(pattern);
                params.add(pattern);
            }

            sql.append("GROUP BY r.id HAVING COUNT(DISTINCT rc.category_id) = ? ");
            params.add(categoryIds.size());
        } else {
            if (keyword != null && !keyword.isBlank()) {
                sql.append("WHERE r.title ILIKE ? OR r.description ILIKE ? ");
                String pattern = "%" + keyword.trim() + "%";
                params.add(pattern);
                params.add(pattern);
            }
        }

        sql.append("ORDER BY r.created_at DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<Recipe> recipes = jdbcTemplate.query(sql.toString(), this::mapRowToRecipe, params.toArray());
        recipes.forEach(this::populateCategories);
        return recipes;
    }

    @Override
    public long countFiltered(String keyword, List<Integer> categoryIds) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM (SELECT r.id FROM recipes r ");

        if (categoryIds != null && !categoryIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(categoryIds.size(), "?"));
            sql.append("JOIN recipe_categories rc ON r.id = rc.recipe_id ");
            sql.append("WHERE rc.category_id IN (").append(placeholders).append(") ");
            params.addAll(categoryIds);

            if (keyword != null && !keyword.isBlank()) {
                sql.append("AND (r.title ILIKE ? OR r.description ILIKE ?) ");
                String pattern = "%" + keyword.trim() + "%";
                params.add(pattern);
                params.add(pattern);
            }

            sql.append("GROUP BY r.id HAVING COUNT(DISTINCT rc.category_id) = ? ");
            params.add(categoryIds.size());
        } else {
            if (keyword != null && !keyword.isBlank()) {
                sql.append("WHERE r.title ILIKE ? OR r.description ILIKE ? ");
                String pattern = "%" + keyword.trim() + "%";
                params.add(pattern);
                params.add(pattern);
            }
        }

        sql.append(") AS filtered_recipes");
        Long count = jdbcTemplate.queryForObject(sql.toString(), Long.class, params.toArray());
        return count != null ? count : 0L;
    }

    @Override
    public List<String> findPhotoPathsByUsername(String username) {
        String sql = "SELECT photo_path FROM recipes WHERE username = ?";
        return jdbcTemplate.queryForList(sql, String.class, username);
    }

    @Override
    public List<CategoryOption> findAllCategories() {
        String sql = "SELECT id, name FROM categories ORDER BY name ASC";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new CategoryOption(
                rs.getInt("id"),
                rs.getString("name")
        ));
    }

    private void populateCategories(Recipe recipe) {
        String sql = """
            SELECT c.id, c.name
            FROM categories c
            JOIN recipe_categories rc ON c.id = rc.category_id
            WHERE rc.recipe_id = ?
            ORDER BY c.name ASC
        """;
        jdbcTemplate.query(sql, rs -> {
            recipe.getCategoryIds().add(rs.getInt("id"));
            recipe.getCategoryNames().add(rs.getString("name"));
        }, recipe.getId());
    }

    private Recipe mapRowToRecipe(ResultSet rs, int rowNum) throws SQLException {
        Recipe recipe = new Recipe();
        recipe.setId(rs.getInt("id"));
        recipe.setUsername(rs.getString("username"));
        recipe.setTitle(rs.getString("title"));
        recipe.setDescription(rs.getString("description"));
        recipe.setInstructions(rs.getString("instructions"));
        recipe.setPhotoPath(rs.getString("photo_path"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            recipe.setCreatedAt(ts.toLocalDateTime());
        }
        return recipe;
    }
}
