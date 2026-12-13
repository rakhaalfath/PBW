package com.example.TugasBesarPBW_K_4.category;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class CategoryRepository {

    private final JdbcTemplate jdbcTemplate;

    public CategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Category> categoryMapper = (rs, rowNum) -> {
        Category c = new Category();
        c.setId(rs.getLong("id"));
        c.setName(rs.getString("name"));
        return c;
    };

    // Dipakai oleh tim Recipe untuk dropdown/checkbox kategori
    public List<Category> findAll() {
        String sql = "SELECT id, name FROM categories ORDER BY name ASC";
        return jdbcTemplate.query(sql, categoryMapper);
    }

    // Search + Sort + Pagination untuk Admin
    public List<Category> findAllFiltered(String keyword, String sortDir, int page, int size) {
        String safeDir = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";
        String searchPattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
        int offset = page * size;

        String sql = String.format("""
            SELECT id, name
            FROM categories
            WHERE LOWER(name) LIKE ?
            ORDER BY name %s
            LIMIT ? OFFSET ?
            """, safeDir);

        return jdbcTemplate.query(sql, categoryMapper, searchPattern, size, offset);
    }

    public int countFiltered(String keyword) {
        String searchPattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
        String sql = "SELECT COUNT(*) FROM categories WHERE LOWER(name) LIKE ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, searchPattern);
        return count != null ? count : 0;
    }

    public boolean existsByNameIgnoreCase(String name) {
        String sql = "SELECT COUNT(*) FROM categories WHERE LOWER(name) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, name.trim());
        return count != null && count > 0;
    }

    public void save(Category category) {
        String sql = "INSERT INTO categories (name) VALUES (?)";
        jdbcTemplate.update(sql, category.getName().trim());
    }

    // Menghapus kategori (baris di recipe_categories otomatis hilang karena ON DELETE CASCADE, recipes aman)
    public void deleteById(Long id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    // Data statistik untuk grafik kategori paling banyak digunakan
    public List<CategoryStatDTO> getCategoryStatistics() {
        String sql = """
            SELECT c.name AS category_name, COUNT(rc.recipe_id) AS recipe_count
            FROM categories c
            LEFT JOIN recipe_categories rc ON c.id = rc.category_id
            GROUP BY c.id, c.name
            ORDER BY recipe_count DESC, c.name ASC
            """;
        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new CategoryStatDTO(rs.getString("category_name"), rs.getInt("recipe_count")));
    }
}