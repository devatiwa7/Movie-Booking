package com.moviebooking.dao;

import com.moviebooking.config.DatabaseConfig;
import com.moviebooking.model.Show;
import com.moviebooking.util.JdbcTemplate;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ShowDAO {
    private DatabaseConfig dbConfig = DatabaseConfig.getInstance();

    public List<Show> findAll() throws SQLException {
        String sql = "SELECT * FROM shows";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToShow);
        }
    }

    public Show findById(Long id) throws SQLException {
        String sql = "SELECT * FROM shows WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.queryForObject(sql, this::mapRowToShow, id);
        }
    }

    public List<Show> findByMovieId(Long movieId) throws SQLException {
        String sql = "SELECT * FROM shows WHERE movie_id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToShow, movieId);
        }
    }

    public List<Show> findByTheaterId(Long theaterId) throws SQLException {
        String sql = "SELECT * FROM shows WHERE theater_id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToShow, theaterId);
        }
    }

    public List<Show> findByMovieAndTheater(Long movieId, Long theaterId) throws SQLException {
        String sql = "SELECT * FROM shows WHERE movie_id = ? AND theater_id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToShow, movieId, theaterId);
        }
    }

    public Long create(Show show) throws SQLException {
        String sql = "INSERT INTO shows (movie_id, theater_id, show_time, show_date, available_seats, total_seats) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.insert(sql, show.getMovieId(), show.getTheaterId(), 
                                  show.getShowTime(), show.getShowDate(), 
                                  show.getAvailableSeats(), show.getTotalSeats());
        }
    }

    public int update(Show show) throws SQLException {
        String sql = "UPDATE shows SET movie_id = ?, theater_id = ?, show_time = ?, show_date = ?, " +
                    "available_seats = ?, total_seats = ? WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, show.getMovieId(), show.getTheaterId(), 
                                 show.getShowTime(), show.getShowDate(), 
                                 show.getAvailableSeats(), show.getTotalSeats(), show.getId());
        }
    }

    public int updateAvailableSeats(Long id, int seatsToReduce) throws SQLException {
        String sql = "UPDATE shows SET available_seats = available_seats - ? WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, seatsToReduce, id);
        }
    }

    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM shows WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, id);
        }
    }

    private Show mapRowToShow(java.sql.ResultSet rs) throws SQLException {
        Show show = new Show();
        show.setId(rs.getLong("id"));
        show.setMovieId(rs.getLong("movie_id"));
        show.setTheaterId(rs.getLong("theater_id"));
        show.setShowTime(rs.getString("show_time"));
        show.setShowDate(rs.getDate("show_date"));
        show.setAvailableSeats(rs.getInt("available_seats"));
        show.setTotalSeats(rs.getInt("total_seats"));
        show.setCreatedAt(rs.getTimestamp("created_at"));
        show.setUpdatedAt(rs.getTimestamp("updated_at"));
        return show;
    }
}
