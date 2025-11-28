import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Booking {
  id?: string;
  movieId: string;
  movieTitle: string;
  userId: string;
  userName: string;
  theaterId?: string;
  theaterName?: string;
  showId?: string;
  showTime?: string;
  showDate?: string;
  seats?: string[];
  numberOfTickets: number;
  basePrice?: number;
  couponCode?: string;
  discount?: number;
  totalPrice: number;
  bookingDate: string;
  status?: 'confirmed' | 'cancelled' | 'pending';
  bookingId?: string;
  paymentStatus?: 'pending' | 'paid' | 'failed' | 'refunded';
  transactionId?: string;
}

@Injectable({
  providedIn: 'root'
})
export class BookingService {
  private apiUrl = 'http://localhost:8080/api/bookings';

  constructor(private http: HttpClient) { }

  // Get all bookings (READ)
  getBookings(): Observable<Booking[]> {
    return this.http.get<Booking[]>(this.apiUrl);
  }

  // Get bookings for a specific user (READ)
  getUserBookings(userId: string): Observable<Booking[]> {
    console.log('Fetching bookings for userId:', userId);
    return this.http.get<Booking[]>(`${this.apiUrl}?userId=${userId}`);
  }

  // Get booked seats for a specific show (READ)
  getBookedSeatsByShow(showId: string): Observable<string[]> {
    console.log('Fetching booked seats for showId:', showId);
    return this.http.get<string[]>(`${this.apiUrl}?showId=${showId}&bookedSeats=true`);
  }

  // Get single booking (READ)
  getBooking(id: string): Observable<Booking> {
    return this.http.get<Booking>(`${this.apiUrl}/${id}`);
  }

  // Get booking by bookingId
  getBookingByBookingId(bookingId: string): Observable<Booking[]> {
    return this.http.get<Booking[]>(`${this.apiUrl}?bookingId=${bookingId}`);
  }

  // Create booking (CREATE)
  createBooking(booking: Booking): Observable<Booking> {
    // Generate booking ID and convert seats array to JSON string for backend
    const bookingWithId = {
      ...booking,
      seats: Array.isArray(booking.seats) ? JSON.stringify(booking.seats) : booking.seats,
      bookingId: this.generateBookingId(),
      status: 'confirmed',
      bookingDate: new Date().toISOString()
    };
    return this.http.post<Booking>(this.apiUrl, bookingWithId);
  }

  // Update booking (UPDATE)
  updateBooking(id: string, booking: Booking): Observable<Booking> {
    return this.http.put<Booking>(`${this.apiUrl}/${id}`, booking);
  }

  // Cancel booking (UPDATE status)
  cancelBooking(id: string): Observable<Booking> {
    return this.getBooking(id).pipe(
      // This will be handled in component to update status to 'cancelled'
    );
  }

  // Delete booking (DELETE)
  deleteBooking(id: string): Observable<void> {
    console.log('Deleting booking from API:', `${this.apiUrl}/${id}`);
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Generate booking ID
  private generateBookingId(): string {
    const timestamp = Date.now();
    const random = Math.floor(Math.random() * 1000);
    return `BK${timestamp}${random}`;
  }
}