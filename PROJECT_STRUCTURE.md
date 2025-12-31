# Project Structure & Task Mapping

## Task 1 & 2: Angular Components, Routing, Services, AuthGuard, Forms

### Components (`src/app/components/`)
```
components/
├── login/                 # User login with template-driven forms
├── signup/                # User registration with form validation
├── home/                  # Movie listing and search
├── movie-details/         # Movie information and show selection
├── seat-selection/        # Seat booking interface
├── bookings/              # User booking history
├── admin-dashboard/       # Admin management panel
└── theme-toggle/          # Dark/Light theme switcher
```

### Routing (`src/app/app.routes.ts`)
```typescript
{ path: 'login', component: LoginComponent }
{ path: 'signup', component: SignupComponent }
{ path: 'home', component: HomeComponent, canActivate: [authGuard] }
{ path: 'movie/:id', component: MovieDetailsComponent, canActivate: [authGuard] }
{ path: 'seats/:showId', component: SeatSelectionComponent, canActivate: [authGuard] }
{ path: 'bookings', component: BookingsComponent, canActivate: [authGuard] }
{ path: 'admin', component: AdminDashboardComponent, canActivate: [authGuard, adminGuard] }
```

### Services (`src/app/services/`)
```
services/
├── auth.service.ts        # Authentication & user management
├── movie.service.ts       # Movie CRUD operations
├── booking.service.ts     # Booking management
├── show.service.ts        # Show schedules
├── theater.service.ts     # Theater information
├── seat.service.ts        # Seat management
├── coupon.service.ts      # Discount coupons
├── payment.service.ts     # Payment processing
└── theme.service.ts       # Theme management
```

### AuthGuard (`src/app/guards/auth.guard.ts`)
- `authGuard`: Protects routes for authenticated users
- `adminGuard`: Restricts admin routes to admin users

---

## Task 3: SQL CRUD Commands, Primary & Foreign Key Relationships

### Database Files (`backend/database/`)
```
database/
├── schema.sql             # Complete database schema with FK relationships
└── sql_crud_examples.sql  # CRUD operations and stored procedures
```

### Key Relationships
```
users (PK: id)
    └──< bookings (FK: user_id)

movies (PK: id)
    ├──< shows (FK: movie_id)
    └──< bookings (FK: movie_id)

theaters (PK: id)
    ├──< shows (FK: theater_id)
    └──< bookings (FK: theater_id)

shows (PK: id)
    ├──< bookings (FK: show_id)
    └──< seats (FK: show_id)
```

---

## Task 4: Spring Boot RestController, RequestMapping

### Controller Files (`backend/src/main/java/com/moviebooking/controller/`)
```
controller/
├── MovieController.java   # @RestController, @GetMapping, @PostMapping
├── BookingController.java # @PathVariable, @RequestBody, @RequestParam
└── AuthController.java    # Login/Signup endpoints
```

### Existing Servlets (`backend/src/main/java/com/moviebooking/servlet/`)
```
servlet/
├── MovieServlet.java      # /api/movies/*
├── BookingServlet.java    # /api/bookings/*
├── ShowServlet.java       # /api/shows/*
├── TheaterServlet.java    # /api/theaters/*
├── LoginServlet.java      # /login
├── SignupServlet.java     # /signup
└── ...
```

---

## Task 5: Angular HTTP Client, Request/Response, JSON

### HTTP Client Configuration (`src/app/app.config.ts`)
```typescript
import { provideHttpClient } from '@angular/common/http';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient()
  ]
};
```

### HTTP Operations in Services
```typescript
// GET Request
this.http.get<Movie[]>(this.apiUrl)

// POST Request
this.http.post<Movie>(this.apiUrl, movie)

// PUT Request
this.http.put<Movie>(`${this.apiUrl}/${id}`, movie)

// DELETE Request
this.http.delete<void>(`${this.apiUrl}/${id}`)
```

---

## Task 6: Jenkinsfile Stages

### File: `Jenkinsfile`
```
Stages:
1. Checkout           - Pull code from Git
2. Install Frontend   - npm install
3. Build Frontend     - ng build --prod
4. Frontend Tests     - ng test
5. Build Backend      - mvn package
6. Backend Tests      - mvn test
7. Build Docker       - docker build
8. Push Images        - docker push
9. Deploy to EC2      - SSH deploy
10. Integration Tests - e2e tests
```

---

## Task 7: Docker Files

### Files Created
```
Dockerfile.frontend    # Angular multi-stage build
backend/Dockerfile.backend  # Java/Tomcat build
docker-compose.yml     # Full stack orchestration
nginx.conf             # Nginx configuration
```

---

## Task 8, 9, 10: Deployment

### Documentation: `DEPLOYMENT_GUIDE.md`
- Jenkins Pipeline creation with Git SCM
- AWS EC2 instance setup
- SSH/CloudShell connection
- Tool configuration (Node.js, Java, Docker)
- Pipeline execution and verification

---

## Quick Start

```bash
# Backend
cd backend
mvn tomcat7:run

# Frontend (new terminal)
npm install
ng serve
```

Access: http://localhost:4200

Test Credentials:
- User: test@example.com / password123
- Admin: admin@example.com / admin123
