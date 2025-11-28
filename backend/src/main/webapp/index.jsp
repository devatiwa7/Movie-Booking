<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Movie Booking API</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 50px;
            background-color: #f4f4f4;
        }
        .container {
            background: white;
            padding: 30px;
            border-radius: 8px;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            max-width: 800px;
            margin: 0 auto;
        }
        h1 {
            color: #333;
        }
        .endpoint {
            background: #f9f9f9;
            padding: 10px;
            margin: 10px 0;
            border-left: 4px solid #4CAF50;
        }
        code {
            background: #e8e8e8;
            padding: 2px 6px;
            border-radius: 3px;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>Movie Booking System API</h1>
        <p>Welcome to the Movie Booking System Backend API</p>
        
        <h2>Available Endpoints:</h2>
        
        <div class="endpoint">
            <h3>Users / Authentication</h3>
            <p><code>GET /api/users</code> - Get all users</p>
            <p><code>GET /api/users?email=x&password=y</code> - Login</p>
            <p><code>POST /api/users</code> - Register user</p>
            <p><code>PUT /api/users/{id}</code> - Update user</p>
            <p><code>DELETE /api/users/{id}</code> - Delete user</p>
        </div>
        
        <div class="endpoint">
            <h3>Movies</h3>
            <p><code>GET /api/movies</code> - Get all movies</p>
            <p><code>GET /api/movies/{id}</code> - Get movie by ID</p>
            <p><code>GET /api/movies?status=now-showing</code> - Filter by status</p>
            <p><code>GET /api/movies?q=search</code> - Search movies</p>
            <p><code>POST /api/movies</code> - Create movie (Admin)</p>
            <p><code>PUT /api/movies/{id}</code> - Update movie (Admin)</p>
            <p><code>DELETE /api/movies/{id}</code> - Delete movie (Admin)</p>
        </div>
        
        <div class="endpoint">
            <h3>Theaters</h3>
            <p><code>GET /api/theaters</code> - Get all theaters</p>
            <p><code>GET /api/theaters/{id}</code> - Get theater by ID</p>
            <p><code>GET /api/theaters?location=Mumbai</code> - Filter by location</p>
            <p><code>POST /api/theaters</code> - Create theater (Admin)</p>
            <p><code>PUT /api/theaters/{id}</code> - Update theater (Admin)</p>
            <p><code>DELETE /api/theaters/{id}</code> - Delete theater (Admin)</p>
        </div>
        
        <div class="endpoint">
            <h3>Shows</h3>
            <p><code>GET /api/shows</code> - Get all shows</p>
            <p><code>GET /api/shows/{id}</code> - Get show by ID</p>
            <p><code>GET /api/shows?movieId=1</code> - Get shows by movie</p>
            <p><code>GET /api/shows?theaterId=1</code> - Get shows by theater</p>
            <p><code>GET /api/shows?movieId=1&theaterId=1</code> - Get shows by movie and theater</p>
            <p><code>POST /api/shows</code> - Create show (Admin)</p>
            <p><code>PUT /api/shows/{id}</code> - Update show (Admin)</p>
            <p><code>DELETE /api/shows/{id}</code> - Delete show (Admin)</p>
        </div>
        
        <div class="endpoint">
            <h3>Bookings</h3>
            <p><code>GET /api/bookings</code> - Get all bookings</p>
            <p><code>GET /api/bookings/{id}</code> - Get booking by ID</p>
            <p><code>GET /api/bookings?userId=1</code> - Get user bookings</p>
            <p><code>POST /api/bookings</code> - Create booking</p>
            <p><code>PUT /api/bookings/{id}</code> - Update booking</p>
            <p><code>DELETE /api/bookings/{id}</code> - Cancel booking</p>
        </div>
        
        <div class="endpoint">
            <h3>Coupons</h3>
            <p><code>GET /api/coupons</code> - Get all coupons</p>
            <p><code>GET /api/coupons/{id}</code> - Get coupon by ID</p>
            <p><code>GET /api/coupons?code=FIRST50</code> - Validate coupon code</p>
            <p><code>GET /api/coupons?active=true</code> - Get active coupons</p>
            <p><code>POST /api/coupons</code> - Create coupon (Admin)</p>
            <p><code>PUT /api/coupons/{id}</code> - Update coupon (Admin)</p>
            <p><code>DELETE /api/coupons/{id}</code> - Delete coupon (Admin)</p>
        </div>
        
        <p><strong>Note:</strong> This API is designed to work with the Angular frontend running on <code>http://localhost:4200</code></p>
    </div>
</body>
</html>
