# Movie Booking System

A full-stack Movie Booking System built with Angular (Frontend) and Java Servlets (Backend).

## 🎬 About the Project

This application allows users to browse movies, view theaters, and book tickets. It features a comprehensive admin dashboard for managing movies, theaters, and shows.

**Key Features:**
*   **User:** Browse movies, book tickets, view booking history.
*   **Admin:** Manage movies, theaters, shows, and coupons.
*   **Tech Stack:** Angular 17+, Java Servlets, MySQL, Apache Tomcat.

---

## ✅ Project Tasks Implementation

### Task 1 & 2: Angular Components, Routing, Services, AuthGuard, Forms
- **Components:** Login, Signup, Home, MovieDetails, SeatSelection, Bookings, AdminDashboard, ThemeToggle
- **Routing:** Configured in `src/app/app.routes.ts` with protected routes
- **Services:** AuthService, MovieService, BookingService, ShowService, TheaterService, etc.
- **AuthGuard:** `src/app/guards/auth.guard.ts` - Protects routes, admin guard for admin pages
- **Forms:** Template-driven forms with ngModel in Login/Signup components

### Task 3: SQL CRUD Commands, Primary and Foreign Key Relationships
- **Schema:** `backend/database/schema.sql` - Complete database with PK/FK relationships
- **CRUD Examples:** `backend/database/sql_crud_examples.sql` - All CRUD operations demonstrated
- **Relationships:** Users → Bookings, Movies → Shows → Bookings, Theaters → Shows

### Task 4: Spring Boot Web Dependency, RestController, RequestMapping
- **Controllers:** `backend/src/main/java/com/moviebooking/controller/`
  - `MovieController.java` - @RestController, @GetMapping, @PostMapping
  - `BookingController.java` - @PathVariable, @RequestBody, @RequestParam
  - `AuthController.java` - Login/Signup REST endpoints
- **Existing Servlets:** Working servlets in `backend/src/main/java/com/moviebooking/servlet/`

### Task 5: Angular HTTP Client Library, HTTP Request/Response, JSON
- **HTTP Client:** Configured in `src/app/app.config.ts` with `provideHttpClient()`
- **Services using HttpClient:**
  - `movie.service.ts` - GET, POST, PUT, DELETE movie operations
  - `booking.service.ts` - Booking CRUD with JSON handling
  - `auth.service.ts` - Login/Signup HTTP requests
- **JSON Handling:** All services handle JSON request/response

### Task 6: Jenkinsfile Stages and Step Declarations
- **File:** `Jenkinsfile` in project root
- **Stages:** Checkout, Install Dependencies, Build Frontend, Tests, Build Backend, Docker Build, Deploy

### Task 7: Dockerfile and Commands to Assemble an Image
- **Frontend:** `Dockerfile.frontend` - Multi-stage build with Nginx
- **Backend:** `backend/Dockerfile.backend` - Maven build with Tomcat
- **Compose:** `docker-compose.yml` - Full stack orchestration
- **Config:** `nginx.conf` - Nginx configuration for Angular SPA

### Task 8, 9, 10: Jenkins Pipeline, AWS EC2, SSH Connection
- **Documentation:** `DEPLOYMENT_GUIDE.md` - Complete deployment instructions
- **Jenkins Setup:** Pipeline creation with Git SCM integration
- **AWS EC2:** Instance setup, security groups, tool configuration
- **SSH/CloudShell:** Connection methods and commands

---

## 📸 Screenshots

<!-- Add your screenshots here -->
<img width="1512" height="949" alt="Image" src="https://github.com/user-attachments/assets/2e88e2b7-0595-4ad6-b6bf-c49e632bfee8" />
<img width="1512" height="949" alt="Image" src="https://github.com/user-attachments/assets/55ce825c-5526-4d4e-a210-8b9f8c90de3a" />
<img width="1512" height="949" alt="Image" src="https://github.com/user-attachments/assets/a039ad8e-520c-4925-b28c-5707c105254e" />
<img width="1512" height="949" alt="Image" src="https://github.com/user-attachments/assets/87ef4b60-9b03-458b-ad68-17d72cc41c9d" />
<img width="1512" height="949" alt="Image" src="https://github.com/user-attachments/assets/f2d6dc44-7a11-4341-9656-f505ab28c364" />


## 🚀 How to Install

### Prerequisites
*   Java JDK 11+
*   Maven 3.6+
*   MySQL 8.0+
*   Node.js 18+

### 1. Database Setup
```bash
mysql -u root -p
CREATE DATABASE movie_booking_db;
exit;

cd backend
mysql -u root -p movie_booking_db < database/schema.sql
```

### 2. Configure Backend
Edit `backend/src/main/java/com/moviebooking/config/DatabaseConfig.java` and update `DB_PASSWORD` with your MySQL password.

### 3. Build Backend
```bash
cd backend
mvn clean package
```

### 4. Install Frontend Dependencies
```bash
npm install
```

## ▶️ How to Run

### 1. Run Backend
```bash
cd backend
mvn tomcat7:run
```
Backend runs on: `http://localhost:8080/`

### 2. Run Frontend
Open a new terminal:
```bash
ng serve
```
Frontend runs on: `http://localhost:4200/`

## 🔑 Test Credentials

*   **User:** `test@example.com` / `password123`
*   **Admin:** `admin@example.com` / `admin123`
