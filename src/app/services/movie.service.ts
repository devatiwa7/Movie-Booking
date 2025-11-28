import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Movie {
  id?: string;
  title: string;
  genre: string;
  duration: string;
  rating: string;
  price: number;
  image: string;
  language: string;
  format: string;
  cast: string[] | string; // Can be array or JSON string from backend
  director: string;
  description: string;
  trailer: string;
  releaseDate: string;
  status: 'now-showing' | 'upcoming';
}

@Injectable({
  providedIn: 'root'
})
export class MovieService {
  private apiUrl = 'http://localhost:8080/api/movies';

  constructor(private http: HttpClient) {}

  // Get all movies (READ)
  getMovies(): Observable<Movie[]> {
    return this.http.get<Movie[]>(this.apiUrl);
  }

  // Get single movie (READ)
  getMovie(id: string): Observable<Movie> {
    return this.http.get<Movie>(`${this.apiUrl}/${id}`);
  }

  // Get movies by status (READ)
  getMoviesByStatus(status: 'now-showing' | 'upcoming'): Observable<Movie[]> {
    return this.http.get<Movie[]>(`${this.apiUrl}?status=${status}`);
  }

  // Search movies
  searchMovies(query: string): Observable<Movie[]> {
    return this.http.get<Movie[]>(`${this.apiUrl}?q=${query}`);
  }

  // Create movie (CREATE) - Admin only
  createMovie(movie: Movie): Observable<Movie> {
    return this.http.post<Movie>(this.apiUrl, movie);
  }

  // Update movie (UPDATE) - Admin only
  updateMovie(id: string, movie: Movie): Observable<Movie> {
    return this.http.put<Movie>(`${this.apiUrl}/${id}`, movie);
  }

  // Delete movie (DELETE) - Admin only
  deleteMovie(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
