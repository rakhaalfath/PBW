package com.example.TugasBesarPBW_K_4.user;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setName(rs.getString("full_name"));
        u.setPassword(rs.getString("password"));
        u.setRole(rs.getString("role"));
        return u;
    };

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, full_name, password, role FROM users WHERE username = ?";
        List<User> users = jdbcTemplate.query(sql, userRowMapper, username);
        return users.stream().findFirst();
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }

    public void save(User user) {
        String sql = "INSERT INTO users (username, full_name, password, role) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                user.getUsername(),
                user.getName(),
                user.getPassword(),
                user.getRole() != null ? user.getRole() : "USER");
    }

    // Search + Sort + Pagination untuk Admin User Management
    public List<User> findAllFiltered(String keyword, String sortField, String sortDir, int page, int size) {
        // Whitelist kolom sort untuk mencegah SQL Injection
        Set<String> allowedFields = Set.of("username", "full_name", "role", "created_at");
        String safeField = allowedFields.contains(sortField) ? sortField : "username";
        String safeDir = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";

        String searchPattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
        int offset = page * size;

        String sql = String.format("""
            SELECT id, username, full_name, password, role
            FROM users
            WHERE LOWER(username) LIKE ? OR LOWER(full_name) LIKE ?
            ORDER BY %s %s
            LIMIT ? OFFSET ?
            """, safeField, safeDir);

        return jdbcTemplate.query(sql, userRowMapper, searchPattern, searchPattern, size, offset);
    }

    public int countFiltered(String keyword) {
        String searchPattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
        String sql = "SELECT COUNT(*) FROM users WHERE LOWER(username) LIKE ? OR LOWER(full_name) LIKE ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, searchPattern, searchPattern);
        return count != null ? count : 0;
    }

    // Ambil daftar nama file foto resep milik user sebelum user dihapus
    public List<String> findRecipePhotosByUserId(Long userId) {
        String sql = "SELECT photo FROM recipes WHERE user_id = ? AND photo IS NOT NULL";
        return jdbcTemplate.queryForList(sql, String.class, userId);
    }

    // Hapus user (otomatis menghapus baris recipes karena ON DELETE CASCADE di PostgreSQL)
    public void deleteById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}