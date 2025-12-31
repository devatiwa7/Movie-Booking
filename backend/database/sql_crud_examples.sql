USE movie_booking_db;

-- CREATE: Insert a new user
INSERT INTO users (email, password, name, role) 
VALUES ('newuser@example.com', 'securepassword', 'New User', 'user');

-- CREATE: Insert a new movie
INSERT INTO movies (title, genre, duration, rating, price, image, language, format, cast, director, description, trailer, release_date, status) 
VALUES (
    'Avatar: The Way of Water',
    'Sci-Fi, Adventure',
    '192 min',
    '7.8',
    350,
    'https://example.com/avatar2.jpg',
    'English',
    'IMAX 3D',
    '["Sam Worthington", "Zoe Saldana", "Sigourney Weaver"]',
    'James Cameron',
    'Jake Sully lives with his newfound family formed on the planet of Pandora.',
    'https://youtube.com/watch?v=avatar2',
    '2022-12-16',
    'now-showing'
);

-- CREATE: Insert a new theater
INSERT INTO theaters (name, location, address, facilities) 
VALUES (
    'IMAX Cinemas - City Center',
    'Delhi',
    'City Center Mall, Connaught Place, New Delhi',
    '["Parking", "Food Court", "IMAX", "Dolby Atmos", "Wheelchair Access"]'
);

-- CREATE: Insert a new show (with Foreign Key references)
INSERT INTO shows (movie_id, theater_id, show_time, show_date, available_seats, total_seats) 
VALUES (
    1,  -- FK: movie_id references movies(id)
    1,  -- FK: theater_id references theaters(id)
    '09:00 PM',
    '2025-01-15',
    100,
    100
);

-- CREATE: Insert a new booking (with multiple Foreign Key references)
INSERT INTO bookings (
    movie_id, movie_title, user_id, user_name, theater_id, theater_name, 
    show_id, show_time, show_date, seats, number_of_tickets, base_price, 
    total_price, status, payment_status
) VALUES (
    1,                              -- FK: movie_id
    'URI: The Surgical Strike',     -- movie_title
    1,                              -- FK: user_id
    'Test User',                    -- user_name
    1,                              -- FK: theater_id
    'PVR Cinemas',                  -- theater_name
    1,                              -- FK: show_id
    '10:00 AM',                     -- show_time
    '2025-01-15',                   -- show_date
    '["A1", "A2", "A3"]',          -- seats (JSON array)
    3,                              -- number_of_tickets
    750,                            -- base_price (3 x 250)
    750,                            -- total_price
    'confirmed',                    -- status
    'paid'                          -- payment_status
);

-- ========================================================================
-- SECTION 3: READ (SELECT) Operations
-- ========================================================================

-- READ: Select all movies
SELECT * FROM movies;

-- READ: Select specific columns from movies
SELECT id, title, genre, rating, price, status FROM movies;

-- READ: Select movie by ID (Primary Key lookup)
SELECT * FROM movies WHERE id = 1;

-- READ: Select movies with filtering
SELECT * FROM movies WHERE status = 'now-showing' ORDER BY rating DESC;

-- READ: Select movies with search
SELECT * FROM movies WHERE title LIKE '%Dark%' OR genre LIKE '%Action%';

-- READ: Select bookings for a specific user (Foreign Key relationship)
SELECT b.*, m.title as movie_name, t.name as theater
FROM bookings b
INNER JOIN movies m ON b.movie_id = m.id
INNER JOIN theaters t ON b.theater_id = t.id
WHERE b.user_id = 1;

-- READ: Select shows for a specific movie with theater details (Multiple JOINs)
SELECT 
    s.id as show_id,
    s.show_time,
    s.show_date,
    s.available_seats,
    m.title as movie_title,
    m.price,
    t.name as theater_name,
    t.location
FROM shows s
INNER JOIN movies m ON s.movie_id = m.id
INNER JOIN theaters t ON s.theater_id = t.id
WHERE m.id = 1
ORDER BY s.show_date, s.show_time;

-- READ: Select users with their booking count (Aggregation with JOIN)
SELECT 
    u.id,
    u.name,
    u.email,
    COUNT(b.id) as total_bookings,
    SUM(b.total_price) as total_spent
FROM users u
LEFT JOIN bookings b ON u.id = b.user_id
GROUP BY u.id, u.name, u.email;

-- READ: Get available seats for a show
SELECT s.available_seats, s.total_seats,
       (s.total_seats - s.available_seats) as booked_seats
FROM shows s WHERE s.id = 1;

-- ========================================================================
-- SECTION 4: UPDATE Operations
-- ========================================================================

-- UPDATE: Update movie price
UPDATE movies 
SET price = 280 
WHERE id = 1;

-- UPDATE: Update multiple fields in a movie
UPDATE movies 
SET 
    rating = '9.1',
    status = 'now-showing',
    updated_at = CURRENT_TIMESTAMP
WHERE id = 1;

-- UPDATE: Update user role to admin
UPDATE users 
SET role = 'admin' 
WHERE email = 'admin@example.com';

-- UPDATE: Update show available seats after booking
UPDATE shows 
SET available_seats = available_seats - 3 
WHERE id = 1;

-- UPDATE: Update booking status to cancelled
UPDATE bookings 
SET 
    status = 'cancelled',
    payment_status = 'refunded',
    updated_at = CURRENT_TIMESTAMP
WHERE id = 1;

-- UPDATE: Apply coupon discount to booking
UPDATE bookings 
SET 
    coupon_code = 'FIRST50',
    discount = 100,
    total_price = base_price - 100
WHERE id = 1 AND coupon_code IS NULL;

-- ========================================================================
-- SECTION 5: DELETE Operations
-- ========================================================================

-- DELETE: Delete a specific booking by ID
DELETE FROM bookings WHERE id = 10;

-- DELETE: Delete all cancelled bookings older than 30 days
DELETE FROM bookings 
WHERE status = 'cancelled' 
AND booking_date < DATE_SUB(CURRENT_DATE, INTERVAL 30 DAY);

-- DELETE: Delete a user (will affect related bookings due to FK constraint)
-- Note: This may fail if user has bookings - handle appropriately
DELETE FROM users WHERE id = 100;

-- DELETE: Delete expired coupons
DELETE FROM coupons WHERE valid_to < CURRENT_DATE;

-- DELETE: Delete shows for past dates
DELETE FROM shows WHERE show_date < CURRENT_DATE;

-- ========================================================================
-- SECTION 6: STORED PROCEDURES for CRUD Operations
-- ========================================================================

-- Procedure: Create a new booking
DELIMITER //
CREATE PROCEDURE CreateBooking(
    IN p_movie_id BIGINT,
    IN p_user_id BIGINT,
    IN p_show_id BIGINT,
    IN p_seats TEXT,
    IN p_num_tickets INT,
    OUT p_booking_id BIGINT
)
BEGIN
    DECLARE v_movie_title VARCHAR(255);
    DECLARE v_user_name VARCHAR(255);
    DECLARE v_theater_id BIGINT;
    DECLARE v_theater_name VARCHAR(255);
    DECLARE v_show_time VARCHAR(50);
    DECLARE v_show_date DATE;
    DECLARE v_price DECIMAL(10,2);
    DECLARE v_total_price DECIMAL(10,2);
    
    -- Get movie details
    SELECT title, price INTO v_movie_title, v_price 
    FROM movies WHERE id = p_movie_id;
    
    -- Get user details
    SELECT name INTO v_user_name FROM users WHERE id = p_user_id;
    
    -- Get show and theater details
    SELECT s.theater_id, s.show_time, s.show_date, t.name 
    INTO v_theater_id, v_show_time, v_show_date, v_theater_name
    FROM shows s
    INNER JOIN theaters t ON s.theater_id = t.id
    WHERE s.id = p_show_id;
    
    -- Calculate total price
    SET v_total_price = v_price * p_num_tickets;
    
    -- Insert booking
    INSERT INTO bookings (
        movie_id, movie_title, user_id, user_name, theater_id, theater_name,
        show_id, show_time, show_date, seats, number_of_tickets, 
        base_price, total_price, status, payment_status
    ) VALUES (
        p_movie_id, v_movie_title, p_user_id, v_user_name, v_theater_id, v_theater_name,
        p_show_id, v_show_time, v_show_date, p_seats, p_num_tickets,
        v_total_price, v_total_price, 'confirmed', 'pending'
    );
    
    SET p_booking_id = LAST_INSERT_ID();
    
    -- Update available seats
    UPDATE shows SET available_seats = available_seats - p_num_tickets 
    WHERE id = p_show_id;
END //
DELIMITER ;

-- Procedure: Get user bookings
DELIMITER //
CREATE PROCEDURE GetUserBookings(IN p_user_id BIGINT)
BEGIN
    SELECT 
        b.*,
        m.image as movie_image,
        t.location as theater_location
    FROM bookings b
    LEFT JOIN movies m ON b.movie_id = m.id
    LEFT JOIN theaters t ON b.theater_id = t.id
    WHERE b.user_id = p_user_id
    ORDER BY b.booking_date DESC;
END //
DELIMITER ;

-- Procedure: Cancel booking
DELIMITER //
CREATE PROCEDURE CancelBooking(IN p_booking_id BIGINT)
BEGIN
    DECLARE v_show_id BIGINT;
    DECLARE v_num_tickets INT;
    
    -- Get booking details
    SELECT show_id, number_of_tickets INTO v_show_id, v_num_tickets
    FROM bookings WHERE id = p_booking_id;
    
    -- Update booking status
    UPDATE bookings 
    SET status = 'cancelled', payment_status = 'refunded'
    WHERE id = p_booking_id;
    
    -- Restore seats to show
    IF v_show_id IS NOT NULL THEN
        UPDATE shows 
        SET available_seats = available_seats + v_num_tickets
        WHERE id = v_show_id;
    END IF;
END //
DELIMITER ;

-- ========================================================================
-- SECTION 7: VIEWS for Common Queries
-- ========================================================================

-- View: Movies with show count
CREATE OR REPLACE VIEW vw_movies_with_shows AS
SELECT 
    m.*,
    COUNT(s.id) as show_count,
    MIN(s.show_date) as next_show_date
FROM movies m
LEFT JOIN shows s ON m.id = s.movie_id AND s.show_date >= CURRENT_DATE
GROUP BY m.id;

-- View: Booking summary by user
CREATE OR REPLACE VIEW vw_user_booking_summary AS
SELECT 
    u.id as user_id,
    u.name,
    u.email,
    COUNT(b.id) as total_bookings,
    SUM(CASE WHEN b.status = 'confirmed' THEN 1 ELSE 0 END) as confirmed_bookings,
    SUM(CASE WHEN b.status = 'cancelled' THEN 1 ELSE 0 END) as cancelled_bookings,
    COALESCE(SUM(CASE WHEN b.status = 'confirmed' THEN b.total_price ELSE 0 END), 0) as total_spent
FROM users u
LEFT JOIN bookings b ON u.id = b.user_id
GROUP BY u.id, u.name, u.email;

-- ========================================================================
-- SECTION 8: INDEX Creation for Performance
-- ========================================================================

-- Index on frequently queried columns
CREATE INDEX idx_movies_status ON movies(status);
CREATE INDEX idx_movies_title ON movies(title);
CREATE INDEX idx_bookings_user_id ON bookings(user_id);
CREATE INDEX idx_bookings_status ON bookings(status);
CREATE INDEX idx_shows_movie_id ON shows(movie_id);
CREATE INDEX idx_shows_date ON shows(show_date);

-- ========================================================================
-- End of SQL CRUD Commands Reference
-- ========================================================================
