package com.moviebooking.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.moviebooking.model.Movie;
import com.moviebooking.service.MovieService;

import java.util.List;
import java.util.Optional;

/**
 * @RestController annotation indicates that this class handles REST requests
 * and automatically serializes responses to JSON
 */
@RestController
@RequestMapping("/api/movies")  // Base URL mapping for all movie endpoints
@CrossOrigin(origins = "http://localhost:4200")  // Enable CORS for Angular frontend
public class MovieController {

    @Autowired
    private MovieService movieService;

    /**
     * GET Request - Retrieve all movies
     * URL: GET /api/movies
     */
    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        List<Movie> movies = movieService.findAll();
        return ResponseEntity.ok(movies);
    }

    /**
     * GET Request - Retrieve movie by ID
     * URL: GET /api/movies/{id}
     * @PathVariable extracts the {id} from the URL path
     */
    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        Optional<Movie> movie = movieService.findById(id);
        return movie.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET Request - Search movies by status
     * URL: GET /api/movies?status=now-showing
     * @RequestParam binds the query parameter to the method parameter
     */
    @GetMapping(params = "status")
    public ResponseEntity<List<Movie>> getMoviesByStatus(@RequestParam("status") String status) {
        List<Movie> movies = movieService.findByStatus(status);
        return ResponseEntity.ok(movies);
    }

    /**
     * POST Request - Create a new movie
     * URL: POST /api/movies
     * @RequestBody automatically deserializes JSON to Movie object
     */
    @PostMapping
    public ResponseEntity<Movie> createMovie(@RequestBody Movie movie) {
        Movie createdMovie = movieService.save(movie);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdMovie);
    }

    /**
     * PUT Request - Update an existing movie
     * URL: PUT /api/movies/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Movie> updateMovie(@PathVariable Long id, @RequestBody Movie movie) {
        movie.setId(id);
        Movie updatedMovie = movieService.save(movie);
        return ResponseEntity.ok(updatedMovie);
    }

    /**
     * DELETE Request - Delete a movie
     * URL: DELETE /api/movies/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

// ========================================================================
// BookingController.java - Spring Boot REST Controller Example
// ========================================================================

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    // GET - Retrieve all bookings
    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        return new ResponseEntity<>(bookingService.findAll(), HttpStatus.OK);
    }

    // GET - Retrieve booking by ID with @PathVariable
    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable("id") Long id) {
        Optional<Booking> booking = bookingService.findById(id);
        return booking.map(b -> new ResponseEntity<>(b, HttpStatus.OK))
                      .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // GET - Retrieve bookings by user ID with @RequestParam
    @GetMapping(params = "userId")
    public ResponseEntity<List<Booking>> getBookingsByUserId(@RequestParam("userId") Long userId) {
        return ResponseEntity.ok(bookingService.findByUserId(userId));
    }

    // POST - Create a new booking with @RequestBody
    @PostMapping
    public ResponseEntity<Booking> createBooking(@RequestBody Booking booking) {
        Booking createdBooking = bookingService.save(booking);
        return new ResponseEntity<>(createdBooking, HttpStatus.CREATED);
    }

    // PUT - Update an existing booking
    @PutMapping("/{id}")
    public ResponseEntity<Booking> updateBooking(@PathVariable Long id, @RequestBody Booking booking) {
        booking.setId(id);
        return ResponseEntity.ok(bookingService.save(booking));
    }

    // DELETE - Remove a booking
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
        bookingService.deleteById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

// ========================================================================
// AuthController.java - Spring Boot Authentication Controller Example
// ========================================================================

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200", allowCredentials = "true")
public class AuthController {

    @Autowired
    private AuthService authService;

    // POST - User Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpSession session) {
        User user = authService.authenticate(loginRequest.getEmail(), loginRequest.getPassword());
        if (user != null) {
            session.setAttribute("currentUser", user);
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
    }

    // POST - User Signup
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest signupRequest) {
        if (authService.userExists(signupRequest.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Email exists"));
        }
        User newUser = authService.createUser(signupRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(newUser);
    }

    // GET - Logout
    @GetMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }
}

// ========================================================================
// Spring Boot Application Entry Point
// ========================================================================

@SpringBootApplication
public class MovieBookingApplication {
    public static void main(String[] args) {
        SpringApplication.run(MovieBookingApplication.class, args);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:4200")
                        .allowedMethods("GET", "POST", "PUT", "DELETE")
                        .allowCredentials(true);
            }
        };
    }
}

/*
 * ========================================================================
 * Spring Boot pom.xml Dependencies (Reference)
 * ========================================================================
 * 
 * <parent>
 *     <groupId>org.springframework.boot</groupId>
 *     <artifactId>spring-boot-starter-parent</artifactId>
 *     <version>3.2.0</version>
 * </parent>
 * 
 * <dependency>
 *     <groupId>org.springframework.boot</groupId>
 *     <artifactId>spring-boot-starter-web</artifactId>
 * </dependency>
 * 
 * <dependency>
 *     <groupId>org.springframework.boot</groupId>
 *     <artifactId>spring-boot-starter-data-jpa</artifactId>
 * </dependency>
 * 
 * ========================================================================
 */
