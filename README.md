# Movie Booking System

A full-stack Movie Booking System built with Angular (Frontend) and Java Servlets (Backend).

## 🎬 About the Project

This application allows users to browse movies, view theaters, and book tickets. It features a comprehensive admin dashboard for managing movies, theaters, and shows.

**Key Features:**
*   **User:** Browse movies, book tickets, view booking history.
*   **Admin:** Manage movies, theaters, shows, and coupons.
*   **Tech Stack:** Angular 17+, Java Servlets, MySQL, Apache Tomcat.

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