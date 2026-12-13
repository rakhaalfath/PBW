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
        u.setUsername(rs.getString("username"));
        u.setName(rs.getString("name"));
        u.setPassword(rs.getString("password"));
        u.setRole(rs.getString("role"));
        return u;
    };

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT username, name, password, role FROM users WHERE username = ?";
        List<User> users = jdbcTemplate.query(sql, userRowMapper, username);
        return users.stream().findFirst();
    }

    public boolean existsByUsername(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE LOWER(username) = LOWER(?)";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }

    public void save(User user) {
        String sql = "INSERT INTO users (username, name, password, role) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                user.getUsername(),
                user.getName(),
                user.getPassword(),
                user.getRole() != null ? user.getRole() : "USER");
    }

    // Search + Sort + Pagination untuk Admin User Management
    public List<User> findAllFiltered(String keyword, String sortField, String sortDir, int page, int size) {
        Set<String> allowedFields = Set.of("username", "name", "role");
        String safeField = allowedFields.contains(sortField) ? sortField : "username";
        String safeDir = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";

        String searchPattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
        int offset = page * size;

        String sql = String.format("""
            SELECT username, name, password, role
            FROM users
            WHERE LOWER(username) LIKE ? OR LOWER(name) LIKE ?
            ORDER BY %s %s
            LIMIT ? OFFSET ?
            """, safeField, safeDir);

        return jdbcTemplate.query(sql, userRowMapper, searchPattern, searchPattern, size, offset);
    }

    public int countFiltered(String keyword) {
        String searchPattern = "%" + (keyword == null ? "" : keyword.trim().toLowerCase()) + "%";
        String sql = "SELECT COUNT(*) FROM users WHERE LOWER(username) LIKE ? OR LOWER(name) LIKE ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, searchPattern, searchPattern);
        return count != null ? count : 0;
    }

    // Ambil daftar photo_path resep milik user sebelum user dihapus
    public List<String> findRecipePhotosByUsername(String username) {
        String sql = "SELECT photo_path FROM recipes WHERE username = ? AND photo_path IS NOT NULL";
        return jdbcTemplate.queryForList(sql, String.class, username);
    }

    // Hapus user berdasarkan username (otomatis menghapus baris recipes karena ON DELETE CASCADE)
    public void deleteByUsername(String username) {
        String sql = "DELETE FROM users WHERE username = ?";
        jdbcTemplate.update(sql, username);
    }
}