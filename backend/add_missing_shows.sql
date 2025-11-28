-- Add shows for Movie ID 4 (Interstellar) and Movie ID 5 (The Matrix)
-- These are missing from the database but needed for the movie details page to work

-- Shows for The Matrix (Movie ID 5)
INSERT INTO shows (movie_id, theater_id, show_time, show_date, available_seats, total_seats)
VALUES 
    (5, 1, '11:00 AM', '2025-11-22', 85, 100),
    (5, 1, '02:30 PM', '2025-11-22', 92, 100),
    (5, 1, '06:00 PM', '2025-11-22', 78, 100),
    (5, 2, '12:00 PM', '2025-11-22', 88, 100),
    (5, 2, '04:00 PM', '2025-11-22', 95, 100),
    (5, 3, '01:00 PM', '2025-11-22', 82, 100),
    (5, 3, '07:30 PM', '2025-11-22', 65, 100);

-- Shows for Interstellar (Movie ID 4)
INSERT INTO shows (movie_id, theater_id, show_time, show_date, available_seats, total_seats)
VALUES 
    (4, 1, '10:30 AM', '2025-11-22', 90, 100),
    (4, 1, '03:00 PM', '2025-11-22', 85, 100),
    (4, 2, '11:30 AM', '2025-11-22', 88, 100),
    (4, 2, '05:00 PM', '2025-11-22', 92, 100),
    (4, 3, '02:00 PM', '2025-11-22', 80, 100),
    (4, 3, '08:00 PM', '2025-11-22', 75, 100);
