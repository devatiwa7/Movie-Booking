import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Seat {
  id?: string;
  showId: string;
  seatNumber: string;
  type: 'regular' | 'premium' | 'vip';
  price: number;
  status: 'available' | 'booked' | 'selected';
}

@Injectable({
  providedIn: 'root'
})
export class SeatService {
  private apiUrl = 'http://localhost:8080/api/seats';

  constructor(private http: HttpClient) {}

  // Get all seats (READ)
  getSeats(): Observable<Seat[]> {
    return this.http.get<Seat[]>(this.apiUrl);
  }

  // Get seats by show ID (READ)
  getSeatsByShow(showId: string): Observable<Seat[]> {
    return this.http.get<Seat[]>(`${this.apiUrl}?showId=${showId}`);
  }

  // Get available seats by show ID (READ)
  getAvailableSeatsByShow(showId: string): Observable<Seat[]> {
    return this.http.get<Seat[]>(`${this.apiUrl}?showId=${showId}&status=available`);
  }

  // Get single seat (READ)
  getSeat(id: string): Observable<Seat> {
    return this.http.get<Seat>(`${this.apiUrl}/${id}`);
  }

  // Create seat (CREATE) - Admin only
  createSeat(seat: Seat): Observable<Seat> {
    return this.http.post<Seat>(this.apiUrl, seat);
  }

  // Update seat (UPDATE)
  updateSeat(id: string, seat: Seat): Observable<Seat> {
    return this.http.put<Seat>(`${this.apiUrl}/${id}`, seat);
  }

  // Book seats - update status to 'booked'
  bookSeats(seatIds: string[]): Observable<any> {
    // This would typically be done in a batch operation
    // For now, we'll handle it in the component
    return new Observable(observer => {
      observer.next({ success: true });
      observer.complete();
    });
  }

  // Delete seat (DELETE) - Admin only
  deleteSeat(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Generate seats for a show
  generateSeatsForShow(showId: string, totalSeats: number, basePrice: number): Seat[] {
    const seats: Seat[] = [];
    const rows = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J'];
    const seatsPerRow = 10;

    for (let i = 0; i < totalSeats; i++) {
      const row = rows[Math.floor(i / seatsPerRow)];
      const seatNum = (i % seatsPerRow) + 1;
      
      let type: 'regular' | 'premium' | 'vip' = 'regular';
      let price = basePrice;

      // First 2 rows are regular
      if (i < 20) {
        type = 'regular';
        price = basePrice;
      }
      // Middle rows are premium
      else if (i < 60) {
        type = 'premium';
        price = basePrice + 50;
      }
      // Last rows are VIP
      else {
        type = 'vip';
        price = basePrice + 100;
      }

      seats.push({
        showId,
        seatNumber: `${row}${seatNum}`,
        type,
        price,
        status: 'available'
      });
    }

    return seats;
  }
}
