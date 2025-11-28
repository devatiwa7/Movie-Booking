package com.moviebooking.dao;

import com.moviebooking.config.DatabaseConfig;
import com.moviebooking.model.Theater;
import com.moviebooking.util.JdbcTemplate;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class TheaterDAO {
    private DatabaseConfig dbConfig = DatabaseConfig.getInstance();

    public List<Theater> findAll() throws SQLException {
        String sql = "SELECT * FROM theaters";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToTheater);
        }
    }

    public Theater findById(Long id) throws SQLException {
        String sql = "SELECT * FROM theaters WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.queryForObject(sql, this::mapRowToTheater, id);
        }
    }

    public List<Theater> findByLocation(String location) throws SQLException {
        String sql = "SELECT * FROM theaters WHERE location = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToTheater, location);
        }
    }

    public Long create(Theater theater) throws SQLException {
        String sql = "INSERT INTO theaters (name, location, address, facilities) VALUES (?, ?, ?, ?)";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.insert(sql, theater.getName(), theater.getLocation(), 
                                  theater.getAddress(), theater.getFacilities());
        }
    }

    public int update(Theater theater) throws SQLException {
        String sql = "UPDATE theaters SET name = ?, location = ?, address = ?, facilities = ? WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, theater.getName(), theater.getLocation(), 
                                 theater.getAddress(), theater.getFacilities(), theater.getId());
        }
    }

    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM theaters WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, id);
        }
    }

    private Theater mapRowToTheater(java.sql.ResultSet rs) throws SQLException {
        Theater theater = new Theater();
        theater.setId(rs.getLong("id"));
        theater.setName(rs.getString("name"));
        theater.setLocation(rs.getString("location"));
        theater.setAddress(rs.getString("address"));
        theater.setFacilities(rs.getString("facilities"));
        theater.setCreatedAt(rs.getTimestamp("created_at"));
        theater.setUpdatedAt(rs.getTimestamp("updated_at"));
        return theater;
    }
}
