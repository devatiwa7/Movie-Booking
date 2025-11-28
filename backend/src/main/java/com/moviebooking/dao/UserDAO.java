package com.moviebooking.dao;

import com.moviebooking.config.DatabaseConfig;
import com.moviebooking.model.User;
import com.moviebooking.util.JdbcTemplate;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class UserDAO {
    private DatabaseConfig dbConfig = DatabaseConfig.getInstance();

    /**
     * Find user by email and password (for login)
     */
    public User findByEmailAndPassword(String email, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.queryForObject(sql, rs -> {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                user.setName(rs.getString("name"));
                user.setRole(rs.getString("role"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                user.setUpdatedAt(rs.getTimestamp("updated_at"));
                return user;
            }, email, password);
        }
    }

    /**
     * Find user by email
     */
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.queryForObject(sql, rs -> {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                user.setName(rs.getString("name"));
                user.setRole(rs.getString("role"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                user.setUpdatedAt(rs.getTimestamp("updated_at"));
                return user;
            }, email);
        }
    }

    /**
     * Find user by ID
     */
    public User findById(Long id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.queryForObject(sql, rs -> {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                user.setName(rs.getString("name"));
                user.setRole(rs.getString("role"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                user.setUpdatedAt(rs.getTimestamp("updated_at"));
                return user;
            }, id);
        }
    }

    /**
     * Find all users
     */
    public List<User> findAll() throws SQLException {
        String sql = "SELECT * FROM users";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, rs -> {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                user.setName(rs.getString("name"));
                user.setRole(rs.getString("role"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                user.setUpdatedAt(rs.getTimestamp("updated_at"));
                return user;
            });
        }
    }

    /**
     * Create a new user (for signup)
     */
    public Long insert(User user) throws SQLException {
        String sql = "INSERT INTO users (email, password, name, role) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.insert(sql, user.getEmail(), user.getPassword(), 
                                  user.getName(), user.getRole());
        }
    }

    /**
     * Create a new user
     */
    public Long create(User user) throws SQLException {
        return insert(user);
    }

    /**
     * Update user
     */
    public int update(User user) throws SQLException {
        String sql = "UPDATE users SET email = ?, password = ?, name = ?, role = ? WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, user.getEmail(), user.getPassword(), 
                                 user.getName(), user.getRole(), user.getId());
        }
    }

    /**
     * Delete user
     */
    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, id);
        }
    }
}
