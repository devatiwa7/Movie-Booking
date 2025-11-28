package com.moviebooking.dao;

import com.moviebooking.config.DatabaseConfig;
import com.moviebooking.model.Coupon;
import com.moviebooking.util.JdbcTemplate;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class CouponDAO {
    private DatabaseConfig dbConfig = DatabaseConfig.getInstance();

    public List<Coupon> findAll() throws SQLException {
        String sql = "SELECT * FROM coupons";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToCoupon);
        }
    }

    public Coupon findById(Long id) throws SQLException {
        String sql = "SELECT * FROM coupons WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.queryForObject(sql, this::mapRowToCoupon, id);
        }
    }

    public Coupon findByCode(String code) throws SQLException {
        String sql = "SELECT * FROM coupons WHERE code = ? AND is_active = true";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.queryForObject(sql, this::mapRowToCoupon, code);
        }
    }

    public List<Coupon> findActiveCoupons() throws SQLException {
        String sql = "SELECT * FROM coupons WHERE is_active = true AND valid_to >= CURDATE()";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.query(sql, this::mapRowToCoupon);
        }
    }

    public Long create(Coupon coupon) throws SQLException {
        String sql = "INSERT INTO coupons (code, description, discount_type, discount_value, min_amount, " +
                    "max_discount, valid_from, valid_to, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.insert(sql, coupon.getCode(), coupon.getDescription(), 
                                  coupon.getDiscountType(), coupon.getDiscountValue(), 
                                  coupon.getMinAmount(), coupon.getMaxDiscount(), 
                                  coupon.getValidFrom(), coupon.getValidTo(), coupon.getIsActive());
        }
    }

    public int update(Coupon coupon) throws SQLException {
        String sql = "UPDATE coupons SET code = ?, description = ?, discount_type = ?, discount_value = ?, " +
                    "min_amount = ?, max_discount = ?, valid_from = ?, valid_to = ?, is_active = ? WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, coupon.getCode(), coupon.getDescription(), 
                                 coupon.getDiscountType(), coupon.getDiscountValue(), 
                                 coupon.getMinAmount(), coupon.getMaxDiscount(), 
                                 coupon.getValidFrom(), coupon.getValidTo(), 
                                 coupon.getIsActive(), coupon.getId());
        }
    }

    public int delete(Long id) throws SQLException {
        String sql = "DELETE FROM coupons WHERE id = ?";
        try (Connection conn = dbConfig.getConnection()) {
            JdbcTemplate template = new JdbcTemplate(conn);
            return template.update(sql, id);
        }
    }

    private Coupon mapRowToCoupon(java.sql.ResultSet rs) throws SQLException {
        Coupon coupon = new Coupon();
        coupon.setId(rs.getLong("id"));
        coupon.setCode(rs.getString("code"));
        coupon.setDescription(rs.getString("description"));
        coupon.setDiscountType(rs.getString("discount_type"));
        coupon.setDiscountValue(rs.getDouble("discount_value"));
        coupon.setMinAmount(rs.getDouble("min_amount"));
        coupon.setMaxDiscount(rs.getDouble("max_discount"));
        coupon.setValidFrom(rs.getDate("valid_from"));
        coupon.setValidTo(rs.getDate("valid_to"));
        coupon.setIsActive(rs.getBoolean("is_active"));
        coupon.setCreatedAt(rs.getTimestamp("created_at"));
        coupon.setUpdatedAt(rs.getTimestamp("updated_at"));
        return coupon;
    }
}
