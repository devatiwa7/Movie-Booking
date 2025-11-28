import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Show {
  id?: string;
  movieId: string;
  theaterId: string;
  showTime: string;
  showDate: string;
  availableSeats: number;
  totalSeats: number;
}

@Injectable({
  providedIn: 'root'
})
export class ShowService {
  private apiUrl = 'http://localhost:8080/api/shows';

  constructor(private http: HttpClient) {}

  // Get all shows (READ)
  getShows(): Observable<Show[]> {
    return this.http.get<Show[]>(this.apiUrl);
  }

  // Get shows by movie ID (READ)
  getShowsByMovie(movieId: string): Observable<Show[]> {
    return this.http.get<Show[]>(`${this.apiUrl}?movieId=${movieId}`);
  }

  // Get shows by theater ID (READ)
  getShowsByTheater(theaterId: string): Observable<Show[]> {
    return this.http.get<Show[]>(`${this.apiUrl}?theaterId=${theaterId}`);
  }

  // Get shows by movie and theater (READ)
  getShowsByMovieAndTheater(movieId: string, theaterId: string): Observable<Show[]> {
    return this.http.get<Show[]>(`${this.apiUrl}?movieId=${movieId}&theaterId=${theaterId}`);
  }

  // Get single show (READ)
  getShow(id: string): Observable<Show> {
    return this.http.get<Show>(`${this.apiUrl}/${id}`);
  }

  // Create show (CREATE) - Admin only
  createShow(show: Show): Observable<Show> {
    return this.http.post<Show>(this.apiUrl, show);
  }

  // Update show (UPDATE) - Admin only
  updateShow(id: string, show: Show): Observable<Show> {
    return this.http.put<Show>(`${this.apiUrl}/${id}`, show);
  }

  // Delete show (DELETE) - Admin only
  deleteShow(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Update available seats
  updateAvailableSeats(id: string, seatsToBook: number): Observable<Show> {
    return this.http.get<Show>(`${this.apiUrl}/${id}`).pipe(
      // This will be handled in component to update the show
    );
  }
}
