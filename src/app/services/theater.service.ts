import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Theater {
  id?: string;
  name: string;
  location: string;
  address: string;
  facilities: string[];
}

@Injectable({
  providedIn: 'root'
})
export class TheaterService {
  private apiUrl = 'http://localhost:8080/api/theaters';

  constructor(private http: HttpClient) {}

  // Get all theaters (READ)
  getTheaters(): Observable<Theater[]> {
    return this.http.get<Theater[]>(this.apiUrl);
  }

  // Get theaters by location (READ)
  getTheatersByLocation(location: string): Observable<Theater[]> {
    return this.http.get<Theater[]>(`${this.apiUrl}?location=${location}`);
  }

  // Get single theater (READ)
  getTheater(id: string): Observable<Theater> {
    return this.http.get<Theater>(`${this.apiUrl}/${id}`);
  }

  // Create theater (CREATE) - Admin only
  createTheater(theater: Theater): Observable<Theater> {
    return this.http.post<Theater>(this.apiUrl, theater);
  }

  // Update theater (UPDATE) - Admin only
  updateTheater(id: string, theater: Theater): Observable<Theater> {
    return this.http.put<Theater>(`${this.apiUrl}/${id}`, theater);
  }

  // Delete theater (DELETE) - Admin only
  deleteTheater(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
