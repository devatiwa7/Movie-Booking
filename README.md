# Movie Booking System

A full-stack Movie Booking System built with Angular (Frontend) and Java Servlets (Backend).

## 🎬 About the Project

This application allows users to browse movies, view theaters, and book tickets. It features a comprehensive admin dashboard for managing movies, theaters, and shows.

**Key Features:**
*   **User:** Browse movies, book tickets, view booking history.
*   **Admin:** Manage movies, theaters, shows, and coupons.
*   **Tech Stack:** Angular 17+, Java Servlets, MySQL, Apache Tomcat.

## 📸 Screenshots

![Login Page](screenshots/login.png)
*Login Page*

![Home Page](screenshots/home.png)
*Home Page - Browse Movies*

![Bookings Page](screenshots/bookings.png)
*My Bookings Page*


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
