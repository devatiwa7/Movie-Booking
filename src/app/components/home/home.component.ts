import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MovieService, Movie } from '../../services/movie.service';
import { BookingService, Booking } from '../../services/booking.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {
  movies: Movie[] = [];
  showBookingModal = false;
  showAddMovieModal = false;
  showEditMovieModal = false;
  selectedMovie: Movie | null = null;
  numberOfTickets = 1;
  errorMessage = '';
  successMessage = '';

  // For movie CRUD
  newMovie: Movie = {
    title: '',
    genre: '',
    duration: '',
    rating: '',
    price: 0,
    image: 'https://via.placeholder.com/300x400/000000/FFFFFF?text=New+Movie',
    language: 'English',
    format: '2D',
    cast: [],
    director: '',
    description: '',
    trailer: '',
    releaseDate: new Date().toISOString().split('T')[0],
    status: 'now-showing'
  };

  editMovie: Movie = {
    title: '',
    genre: '',
    duration: '',
    rating: '',
    price: 0,
    image: '',
    language: 'English',
    format: '2D',
    cast: [],
    director: '',
    description: '',
    trailer: '',
    releaseDate: '',
    status: 'now-showing'
  };

  constructor(
    private movieService: MovieService,
    private bookingService: BookingService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadMovies();
  }

  loadMovies(): void {
    this.movieService.getMovies().subscribe({
      next: (movies) => {
        // Parse cast if it's a string
        this.movies = movies.map(movie => {
          if (movie.cast && typeof movie.cast === 'string') {
            try {
              movie.cast = JSON.parse(movie.cast as any);
            } catch (e) {
              movie.cast = [];
            }
          }
          return movie;
        });
      },
      error: (error) => {
        console.error('Error loading movies:', error);
        this.errorMessage = 'Failed to load movies';
      }
    });
  }

  viewMovieDetails(movie: Movie): void {
    this.router.navigate(['/movie', movie.id]);
  }

  openBookingModal(movie: Movie): void {
    // Redirect to movie details page for new booking flow
    this.viewMovieDetails(movie);
  }

  openQuickBookingModal(movie: Movie): void {
    // Keep old quick booking for backwards compatibility
    this.selectedMovie = movie;
    this.numberOfTickets = 1;
    this.showBookingModal = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  closeBookingModal(): void {
    this.showBookingModal = false;
    this.selectedMovie = null;
  }

  confirmBooking(): void {
    if (!this.selectedMovie) return;

    const user = this.authService.getCurrentUser();
    if (!user || !user.id) {
      this.errorMessage = 'You must be logged in to book tickets';
      return;
    }

    const booking: Booking = {
      movieId: this.selectedMovie.id!,
      movieTitle: this.selectedMovie.title,
      userId: user.id,
      userName: user.name,
      numberOfTickets: this.numberOfTickets,
      totalPrice: this.selectedMovie.price * this.numberOfTickets,
      bookingDate: new Date().toISOString()
    };

    this.bookingService.createBooking(booking).subscribe({
      next: (response) => {
        this.successMessage = 'Booking successful!';
        setTimeout(() => {
          this.closeBookingModal();
          this.router.navigate(['/bookings']);
        }, 1500);
      },
      error: (error) => {
        console.error('Booking error:', error);
        this.errorMessage = 'Failed to create booking';
      }
    });
  }

  // CRUD Operations for Movies
  openAddMovieModal(): void {
    this.newMovie = {
      title: '',
      genre: '',
      duration: '',
      rating: '',
      price: 0,
      image: 'https://via.placeholder.com/300x400/000000/FFFFFF?text=New+Movie',
      language: 'English',
      format: '2D',
      cast: [],
      director: '',
      description: '',
      trailer: '',
      releaseDate: new Date().toISOString().split('T')[0],
      status: 'now-showing'
    };
    this.showAddMovieModal = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  closeAddMovieModal(): void {
    this.showAddMovieModal = false;
  }

  addMovie(): void {
    if (!this.newMovie.title || !this.newMovie.genre || this.newMovie.price <= 0) {
      this.errorMessage = 'Please fill in all required fields';
      return;
    }

    this.movieService.createMovie(this.newMovie).subscribe({
      next: (movie) => {
        this.successMessage = 'Movie added successfully!';
        this.loadMovies();
        setTimeout(() => {
          this.closeAddMovieModal();
        }, 1000);
      },
      error: (error) => {
        console.error('Error adding movie:', error);
        this.errorMessage = 'Failed to add movie';
      }
    });
  }

  openEditMovieModal(movie: Movie): void {
    this.editMovie = { ...movie };
    this.selectedMovie = movie;
    this.showEditMovieModal = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  closeEditMovieModal(): void {
    this.showEditMovieModal = false;
    this.selectedMovie = null;
  }

  updateMovie(): void {
    if (!this.editMovie.id) return;

    this.movieService.updateMovie(this.editMovie.id, this.editMovie).subscribe({
      next: (movie) => {
        this.successMessage = 'Movie updated successfully!';
        this.loadMovies();
        setTimeout(() => {
          this.closeEditMovieModal();
        }, 1000);
      },
      error: (error) => {
        console.error('Error updating movie:', error);
        this.errorMessage = 'Failed to update movie';
      }
    });
  }

  deleteMovie(movie: Movie): void {
    if (!movie.id) return;

    if (confirm(`Are you sure you want to delete "${movie.title}"?`)) {
      this.movieService.deleteMovie(movie.id).subscribe({
        next: () => {
          this.loadMovies();
        },
        error: (error) => {
          console.error('Error deleting movie:', error);
          alert('Failed to delete movie');
        }
      });
    }
  }

  isAdmin(): boolean {
    return this.authService.isAdmin();
  }
}
