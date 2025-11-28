package com.moviebooking.dao;

import com.moviebooking.config.DatabaseConfig;
import com.moviebooking.model.Movie;
import com.moviebooking.util.JdbcTemplate;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class MovieDAO {
    private DatabaseConfig dbConfig = DatabaseConfig.getInstance();

    /**
     * Find all movies
     */
    public List<Movie> findAll() throws SQLException {
        String sql = "SELECT * FROM movies";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToMovie);
        }
    }

    /**
     * Find movie by ID
     */
    public Movie findById(Long id) throws SQLException {
        String sql = "SELECT * FROM movies WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.queryForObject(sql, this::mapRowToMovie, id);
        }
    }

    /**
     * Find movies by status
     */
    public List<Movie> findByStatus(String status) throws SQLException {
        String sql = "SELECT * FROM movies WHERE status = ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToMovie, status);
        }
    }

    /**
     * Search movies by title
     */
    public List<Movie> searchByTitle(String query) throws SQLException {
        String sql = "SELECT * FROM movies WHERE title LIKE ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToMovie, "%" + query + "%");
        }
    }

    /**
     * Search movies by title or genre
     */
    public List<Movie> searchMovies(String query) throws SQLException {
        String sql = "SELECT * FROM movies WHERE title LIKE ? OR genre LIKE ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            String searchPattern = "%" + query + "%";
            return template.query(sql, this::mapRowToMovie, searchPattern, searchPattern);
        }
    }

    /**
     * Create a new movie
     */
    public Long create(Movie movie) throws SQLException {
        String sql = "INSERT INTO movies (title, genre, duration, rating, price, image, language, " +
                    "format, cast, director, description, trailer, release_date, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.insert(sql, 
                movie.getTitle(), movie.getGenre(), movie.getDuration(), movie.getRating(),
                movie.getPrice(), movie.getImage(), movie.getLanguage(), movie.getFormat(),
                movie.getCast(), movie.getDirector(), movie.getDescription(), movie.getTrailer(),
                movie.getReleaseDate(), movie.getStatus()
            );
        }
    }

    /**
     * Update movie
     */
    public int update(Movie movie) throws SQLException {
        String sql = "UPDATE movies SET title = ?, genre = ?, duration = ?, rating = ?, price = ?, " +
                    "image = ?, language = ?, format = ?, cast = ?, director = ?, description = ?, " +
                    "trailer = ?, release_date = ?, status = ? WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql,
                movie.getTitle(), movie.getGenre(), movie.getDuration(), movie.getRating(),
                movie.getPrice(), movie.getImage(), movie.getLanguage(), movie.getFormat(),
                movie.getCast(), movie.getDirector(), movie.getDescription(), movie.getTrailer(),
                movie.getReleaseDate(), movie.getStatus(), movie.getId()
            );
        }
    }

    /**
     * Delete movie
     */
    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM movies WHERE id = ?";
        
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, id);
        }
    }

    /**
     * Map ResultSet row to Movie object
     */
    private Movie mapRowToMovie(java.sql.ResultSet rs) throws SQLException {
        Movie movie = new Movie();
        movie.setId(rs.getLong("id"));
        movie.setTitle(rs.getString("title"));
        movie.setGenre(rs.getString("genre"));
        movie.setDuration(rs.getString("duration"));
        movie.setRating(rs.getString("rating"));
        movie.setPrice(rs.getDouble("price"));
        movie.setImage(rs.getString("image"));
        movie.setLanguage(rs.getString("language"));
        movie.setFormat(rs.getString("format"));
        movie.setCast(rs.getString("cast"));
        movie.setDirector(rs.getString("director"));
        movie.setDescription(rs.getString("description"));
        movie.setTrailer(rs.getString("trailer"));
        movie.setReleaseDate(rs.getDate("release_date"));
        movie.setStatus(rs.getString("status"));
        movie.setCreatedAt(rs.getTimestamp("created_at"));
        movie.setUpdatedAt(rs.getTimestamp("updated_at"));
        return movie;
    }
}
