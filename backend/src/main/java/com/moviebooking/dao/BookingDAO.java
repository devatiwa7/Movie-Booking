package com.moviebooking.dao;

import com.moviebooking.config.DatabaseConfig;
import com.moviebooking.model.Booking;
import com.moviebooking.util.JdbcTemplate;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class BookingDAO {
    private DatabaseConfig dbConfig = DatabaseConfig.getInstance();

    public List<Booking> findAll() throws SQLException {
        String sql = "SELECT * FROM bookings";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToBooking);
        }
    }

    public Booking findById(Long id) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.queryForObject(sql, this::mapRowToBooking, id);
        }
    }

    public List<Booking> findByUserId(Long userId) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE user_id = ? ORDER BY booking_date DESC";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToBooking, userId);
        }
    }

    public List<Booking> findByMovieId(Long movieId) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE movie_id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToBooking, movieId);
        }
    }

    public List<Booking> findByShowId(Long showId) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE show_id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToBooking, showId);
        }
    }

    public Long create(Booking booking) throws SQLException {
        String sql = "INSERT INTO bookings (movie_id, movie_title, user_id, user_name, theater_id, " +
                    "theater_name, show_id, show_time, show_date, seats, number_of_tickets, " +
                    "base_price, coupon_code, discount, total_price, status, payment_status, transaction_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.insert(sql, 
                booking.getMovieId(), booking.getMovieTitle(), booking.getUserId(), booking.getUserName(),
                booking.getTheaterId(), booking.getTheaterName(), booking.getShowId(), booking.getShowTime(),
                booking.getShowDate(), booking.getSeats(), booking.getNumberOfTickets(), booking.getBasePrice(),
                booking.getCouponCode(), booking.getDiscount(), booking.getTotalPrice(), 
                booking.getStatus(), booking.getPaymentStatus(), booking.getTransactionId()
            );
        }
    }

    public int update(Booking booking) throws SQLException {
        String sql = "UPDATE bookings SET status = ?, payment_status = ?, transaction_id = ? WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, booking.getStatus(), booking.getPaymentStatus(), 
                                 booking.getTransactionId(), booking.getId());
        }
    }

    public int updateStatus(Long id, String status) throws SQLException {
        String sql = "UPDATE bookings SET status = ? WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, status, id);
        }
    }

    public int updatePaymentStatus(Long id, String paymentStatus, String transactionId) throws SQLException {
        String sql = "UPDATE bookings SET payment_status = ?, transaction_id = ? WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, paymentStatus, transactionId, id);
        }
    }

    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM bookings WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, id);
        }
    }

    private Booking mapRowToBooking(java.sql.ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setId(rs.getLong("id"));
        booking.setMovieId(rs.getLong("movie_id"));
        booking.setMovieTitle(rs.getString("movie_title"));
        booking.setUserId(rs.getLong("user_id"));
        booking.setUserName(rs.getString("user_name"));
        booking.setTheaterId(rs.getLong("theater_id"));
        booking.setTheaterName(rs.getString("theater_name"));
        booking.setShowId(rs.getLong("show_id"));
        booking.setShowTime(rs.getString("show_time"));
        booking.setShowDate(rs.getDate("show_date"));
        booking.setSeats(rs.getString("seats"));
        booking.setNumberOfTickets(rs.getInt("number_of_tickets"));
        booking.setBasePrice(rs.getDouble("base_price"));
        booking.setCouponCode(rs.getString("coupon_code"));
        booking.setDiscount(rs.getDouble("discount"));
        booking.setTotalPrice(rs.getDouble("total_price"));
        booking.setBookingDate(rs.getTimestamp("booking_date"));
        booking.setStatus(rs.getString("status"));
        booking.setPaymentStatus(rs.getString("payment_status"));
        booking.setTransactionId(rs.getString("transaction_id"));
        booking.setCreatedAt(rs.getTimestamp("created_at"));
        booking.setUpdatedAt(rs.getTimestamp("updated_at"));
        return booking;
    }
}
