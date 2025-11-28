-- Create Database
CREATE DATABASE IF NOT EXISTS movie_booking_db;
USE movie_booking_db;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    role ENUM('user', 'admin') DEFAULT 'user',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Movies Table
CREATE TABLE IF NOT EXISTS movies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    genre VARCHAR(255),
    duration VARCHAR(50),
    rating VARCHAR(10),
    price DECIMAL(10, 2),
    image TEXT,
    language VARCHAR(50),
    format VARCHAR(50),
    cast TEXT, -- Store as JSON string
    director VARCHAR(255),
    description TEXT,
    trailer TEXT,
    release_date DATE,
    status ENUM('now-showing', 'upcoming') DEFAULT 'now-showing',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Theaters Table
CREATE TABLE IF NOT EXISTS theaters (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    address TEXT,
    facilities TEXT, -- Store as JSON string
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Shows Table
CREATE TABLE IF NOT EXISTS shows (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    movie_id BIGINT NOT NULL,
    theater_id BIGINT NOT NULL,
    show_time VARCHAR(50),
    show_date DATE,
    available_seats INT DEFAULT 0,
    total_seats INT DEFAULT 100,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (movie_id) REFERENCES movies(id) ON DELETE CASCADE,
    FOREIGN KEY (theater_id) REFERENCES theaters(id) ON DELETE CASCADE
);

-- Coupons Table
CREATE TABLE IF NOT EXISTS coupons (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) UNIQUE NOT NULL,
    description TEXT,
    discount_type ENUM('percentage', 'fixed') DEFAULT 'percentage',
    discount_value DECIMAL(10, 2),
    min_amount DECIMAL(10, 2) DEFAULT 0,
    max_discount DECIMAL(10, 2),
    valid_from DATE,
    valid_to DATE,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Bookings Table
CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    movie_id BIGINT NOT NULL,
    movie_title VARCHAR(255),
    user_id BIGINT NOT NULL,
    user_name VARCHAR(255),
    theater_id BIGINT,
    theater_name VARCHAR(255),
    show_id BIGINT,
    show_time VARCHAR(50),
    show_date DATE,
    seats TEXT, -- Store as JSON string
    number_of_tickets INT,
    base_price DECIMAL(10, 2),
    coupon_code VARCHAR(50),
    discount DECIMAL(10, 2) DEFAULT 0,
    total_price DECIMAL(10, 2),
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('confirmed', 'cancelled', 'pending') DEFAULT 'confirmed',
    payment_status ENUM('pending', 'paid', 'failed', 'refunded') DEFAULT 'pending',
    transaction_id VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (movie_id) REFERENCES movies(id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (theater_id) REFERENCES theaters(id),
    FOREIGN KEY (show_id) REFERENCES shows(id)
);

-- Seats Table (for seat management)
CREATE TABLE IF NOT EXISTS seats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    show_id BIGINT NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    is_booked BOOLEAN DEFAULT false,
    booking_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (show_id) REFERENCES shows(id) ON DELETE CASCADE,
    FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE SET NULL,
    UNIQUE KEY unique_seat (show_id, seat_number)
);

-- Insert Sample Data

-- Insert Users
INSERT INTO users (id, email, password, name, role) VALUES
(1, 'test@example.com', 'password123', 'Test User', 'user'),
(2, 'admin@example.com', 'admin123', 'Admin', 'admin'),
(3, 'dev@gmail.com', '123456', 'Devanshu Tiwari', 'user');

-- Insert Movies
INSERT INTO movies (id, title, genre, duration, rating, price, image, language, format, cast, director, description, trailer, release_date, status) VALUES
(1, 'URI: The Surgical Strike', 'Action, Drama', '138 min', '8.9', 250, 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSZC6Sky1OhpfJWciD0wr9rwEJQJqCa9I5RyA&s', 'Hindi', '2D', '["Vicky Kaushal","Yami Gautam","Paresh Rawal"]', 'Aditya Dhar', 'Indian army special forces execute a covert operation, avenging the killing of fellow army men at their base by a terrorist group.', 'https://www.youtube.com/watch?v=Cg8sbRFS3zU', '2019-01-11', 'now-showing'),
(2, 'Inception', 'Sci-Fi, Action', '148 min', '8.8', 200, 'https://www.tallengestore.com/cdn/shop/products/Inception-LeonardoDiCaprio-ChristopherNolan-HollywoodSciFiMoviePoster_66029b94-50ae-494c-b11d-60a3d91268b5.jpg?v=1685582036', 'English', 'IMAX 3D', '["Leonardo DiCaprio","Joseph Gordon-Levitt","Ellen Page"]', 'Christopher Nolan', 'A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea.', 'https://www.youtube.com/watch?v=YoHD9XEInc0', '2010-07-16', 'now-showing'),
(3, 'The Dark Knight', 'Action, Crime', '152 min', '9.0', 220, 'https://www.tallengestore.com/cdn/shop/products/03_1acee272-fb7c-47c5-97b0-37c2bdfb600a.jpg?v=1485870150', 'English', 'IMAX', '["Christian Bale","Heath Ledger","Aaron Eckhart"]', 'Christopher Nolan', 'When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest tests.', 'https://www.youtube.com/watch?v=EXeTwQWrcwY', '2008-07-18', 'now-showing'),
(4, 'Interstellar', 'Sci-Fi, Drama', '169 min', '8.6', 180, 'https://images-cdn.ubuy.co.in/652f55199a6c9954080795c3-interstellar-movie-poster-12-x-18-inch.jpg', 'English', 'IMAX', '["Matthew McConaughey","Anne Hathaway","Jessica Chastain"]', 'Christopher Nolan', 'A team of explorers travel through a wormhole in space in an attempt to ensure humanity survival.', 'https://www.youtube.com/watch?v=zSWdZVtXT7E', '2014-11-07', 'upcoming'),
(5, 'The Matrix', 'Sci-Fi, Action', '136 min', '8.7', 250, 'https://m.media-amazon.com/images/I/51oQqzZoZpL._AC_UF894,1000_QL80_.jpg', 'English', '2D', '["Keanu Reeves","Laurence Fishburne","Carrie-Anne Moss"]', 'Lana Wachowski', 'A computer hacker learns from mysterious rebels about the true nature of his reality and his role in the war against its controllers.', 'https://www.youtube.com/watch?v=vKQi3bBA1y8', '1999-03-31', 'now-showing');

-- Insert Theaters
INSERT INTO theaters (id, name, location, address, facilities) VALUES
(1, 'PVR Cinemas - Phoenix Mall', 'Mumbai', 'Phoenix Mall, Lower Parel, Mumbai', '["Parking","Food Court","3D","IMAX"]'),
(2, 'INOX - R City Mall', 'Mumbai', 'R City Mall, Ghatkopar, Mumbai', '["Parking","Food Court","Dolby Atmos"]'),
(3, 'Cinepolis - Andheri', 'Mumbai', 'Fun Republic Mall, Andheri West, Mumbai', '["Parking","Food Court","4DX","Recliner Seats"]');

-- Insert Shows
INSERT INTO shows (id, movie_id, theater_id, show_time, show_date, available_seats, total_seats) VALUES
(1, 1, 1, '10:00 AM', '2025-10-31', 80, 100),
(2, 1, 1, '01:30 PM', '2025-10-31', 95, 100),
(3, 1, 1, '05:00 PM', '2025-10-31', 70, 100),
(4, 1, 2, '11:00 AM', '2025-10-31', 88, 100),
(5, 2, 1, '02:00 PM', '2025-10-31', 60, 100),
(6, 2, 3, '06:30 PM', '2025-10-31', 75, 100),
(7, 3, 2, '03:00 PM', '2025-10-31', 82, 100),
(8, 3, 3, '08:00 PM', '2025-10-31', 55, 100);

-- Insert Coupons
INSERT INTO coupons (id, code, description, discount_type, discount_value, min_amount, max_discount, valid_from, valid_to, is_active) VALUES
(1, 'FIRST50', '50% off on first booking', 'percentage', 50, 0, 200, '2025-01-01', '2025-12-31', true),
(2, 'SAVE100', '₹100 off on bookings above ₹500', 'fixed', 100, 500, 100, '2025-01-01', '2025-12-31', true),
(3, 'WEEKEND20', '20% off on weekend bookings', 'percentage', 20, 300, 150, '2025-01-01', '2025-12-31', true);

-- Insert Sample Bookings
INSERT INTO bookings (id, movie_id, movie_title, user_id, user_name, number_of_tickets, total_price, booking_date, status, payment_status) VALUES
(1, 1, 'URI: The Surgical Strike', 1, 'Test User', 1, 250, '2025-10-21 16:27:40', 'confirmed', 'pending'),
(2, 2, 'Inception', 3, 'Devanshu Tiwari', 2, 400, '2025-10-31 10:00:00', 'confirmed', 'pending'),
(3, 3, 'The Dark Knight', 3, 'Devanshu Tiwari', 1, 220, '2025-10-31 11:00:00', 'confirmed', 'paid');
