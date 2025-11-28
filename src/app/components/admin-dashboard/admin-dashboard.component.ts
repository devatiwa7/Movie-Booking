import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MovieService, Movie } from '../../services/movie.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit {
  movies: Movie[] = [];
  showAddMovieModal = false;
  showEditMovieModal = false;
  selectedMovie: Movie | null = null;
  errorMessage = '';
  successMessage = '';
  currentUser: any = null;

  // New movie form
  newMovie: Movie = {
    title: '',
    genre: '',
    duration: '',
    rating: '',
    price: 0,
    image: 'https://via.placeholder.com/300x400/000000/FFFFFF?text=Movie+Poster',
    language: 'English',
    format: '2D',
    cast: [],
    director: '',
    description: '',
    trailer: '',
    releaseDate: new Date().toISOString().split('T')[0],
    status: 'now-showing'
  };

  // Edit movie form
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

  // For cast input
  newCastMember = '';
  editCastMember = '';

  constructor(
    private movieService: MovieService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    // Check if user is admin
    this.currentUser = this.authService.getCurrentUser();
    if (!this.authService.isAdmin()) {
      alert('Access Denied! Only admins can access this page.');
      this.router.navigate(['/home']);
      return;
    }
    this.loadMovies();
  }

  loadMovies(): void {
    this.movieService.getMovies().subscribe({
      next: (movies) => {
        this.movies = movies;
      },
      error: (error) => {
        console.error('Error loading movies:', error);
        this.errorMessage = 'Failed to load movies';
      }
    });
  }

  // Add Movie
  openAddMovieModal(): void {
    this.newMovie = {
      title: '',
      genre: '',
      duration: '',
      rating: '',
      price: 0,
      image: 'https://via.placeholder.com/300x400/000000/FFFFFF?text=Movie+Poster',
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
    this.newCastMember = '';
  }

  addCastMember(): void {
    if (this.newCastMember.trim()) {
      if (!Array.isArray(this.newMovie.cast)) {
        this.newMovie.cast = [];
      }
      (this.newMovie.cast as string[]).push(this.newCastMember.trim());
      this.newCastMember = '';
    }
  }

  removeCastMember(index: number): void {
    if (Array.isArray(this.newMovie.cast)) {
      this.newMovie.cast.splice(index, 1);
    }
  }

  addMovie(): void {
    if (!this.validateMovie(this.newMovie)) {
      return;
    }

    this.movieService.createMovie(this.newMovie).subscribe({
      next: (movie) => {
        this.successMessage = 'Movie added successfully!';
        this.loadMovies();
        setTimeout(() => {
          this.closeAddMovieModal();
        }, 1500);
      },
      error: (error) => {
        console.error('Error adding movie:', error);
        this.errorMessage = 'Failed to add movie';
      }
    });
  }

  // Edit Movie
  openEditMovieModal(movie: Movie): void {
    this.editMovie = { ...movie, cast: [...movie.cast] };
    this.selectedMovie = movie;
    this.showEditMovieModal = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  closeEditMovieModal(): void {
    this.showEditMovieModal = false;
    this.selectedMovie = null;
    this.editCastMember = '';
  }

  addEditCastMember(): void {
    if (this.editCastMember.trim()) {
      if (!Array.isArray(this.editMovie.cast)) {
        this.editMovie.cast = [];
      }
      (this.editMovie.cast as string[]).push(this.editCastMember.trim());
      this.editCastMember = '';
    }
  }

  removeEditCastMember(index: number): void {
    if (Array.isArray(this.editMovie.cast)) {
      this.editMovie.cast.splice(index, 1);
    }
  }

  updateMovie(): void {
    if (!this.editMovie.id || !this.validateMovie(this.editMovie)) {
      return;
    }

    this.movieService.updateMovie(this.editMovie.id, this.editMovie).subscribe({
      next: (movie) => {
        this.successMessage = 'Movie updated successfully!';
        this.loadMovies();
        setTimeout(() => {
          this.closeEditMovieModal();
        }, 1500);
      },
      error: (error) => {
        console.error('Error updating movie:', error);
        this.errorMessage = 'Failed to update movie';
      }
    });
  }

  // Delete Movie
  deleteMovie(movie: Movie): void {
    if (!movie.id) return;

    if (confirm(`Are you sure you want to delete "${movie.title}"? This action cannot be undone.`)) {
      this.movieService.deleteMovie(movie.id).subscribe({
        next: () => {
          this.successMessage = 'Movie deleted successfully!';
          this.loadMovies();
          setTimeout(() => {
            this.successMessage = '';
          }, 2000);
        },
        error: (error) => {
          console.error('Error deleting movie:', error);
          this.errorMessage = 'Failed to delete movie';
        }
      });
    }
  }

  // Validation
  validateMovie(movie: Movie): boolean {
    if (!movie.title.trim()) {
      this.errorMessage = 'Movie title is required';
      return false;
    }
    if (!movie.genre.trim()) {
      this.errorMessage = 'Genre is required';
      return false;
    }
    if (!movie.duration.trim()) {
      this.errorMessage = 'Duration is required';
      return false;
    }
    if (!movie.rating.trim()) {
      this.errorMessage = 'Rating is required';
      return false;
    }
    if (movie.price <= 0) {
      this.errorMessage = 'Price must be greater than 0';
      return false;
    }
    if (!movie.director.trim()) {
      this.errorMessage = 'Director name is required';
      return false;
    }
    if (!movie.description.trim()) {
      this.errorMessage = 'Description is required';
      return false;
    }
    return true;
  }

  // Logout
  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  // Navigate to home
  goToHome(): void {
    this.router.navigate(['/home']);
  }

  // Helper methods for cast handling
  getNewMovieCast(): string[] {
    return Array.isArray(this.newMovie.cast) ? this.newMovie.cast : [];
  }

  getEditMovieCast(): string[] {
    return Array.isArray(this.editMovie.cast) ? this.editMovie.cast : [];
  }
}
