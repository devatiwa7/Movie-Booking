import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { BookingService } from '../../services/booking.service';

@Component({
  selector: 'app-seat-selection',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './seat-selection.component.html',
  styleUrls: ['./seat-selection.component.css']
})
export class SeatSelectionComponent implements OnInit {
  showId: string = '';
  movieId: string = '';
  movieTitle: string = '';
  theaterId: string = '';
  theaterName: string = '';
  showTime: string = '';
  showDate: string = '';

  rows = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'];
  seatsPerRow = 10;
  selectedSeats: string[] = [];
  bookedSeats: string[] = []; // Will be fetched from backend

  pricePerSeat = 250;

  errorMessage = '';
  successMessage = '';
  loading = false;
  loadingSeats = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private bookingService: BookingService
  ) { }

  ngOnInit(): void {
    // Get route params
    this.showId = this.route.snapshot.paramMap.get('showId') || '';

    // Get query params
    this.route.queryParams.subscribe(params => {
      this.movieId = params['movieId'] || '';
      this.movieTitle = params['movieTitle'] || '';
      this.theaterId = params['theaterId'] || '';
      this.theaterName = params['theaterName'] || '';
      this.showTime = params['showTime'] || '';
      this.showDate = params['showDate'] || '';
    });

    // Fetch booked seats for this show
    this.loadBookedSeats();
  }

  loadBookedSeats(): void {
    if (!this.showId) {
      console.warn('No showId provided, cannot fetch booked seats');
      return;
    }

    this.loadingSeats = true;
    this.bookingService.getBookedSeatsByShow(this.showId).subscribe({
      next: (seats) => {
        this.bookedSeats = seats;
        console.log('Loaded booked seats:', this.bookedSeats);
        this.loadingSeats = false;
      },
      error: (error) => {
        console.error('Error loading booked seats:', error);
        this.errorMessage = 'Failed to load seat availability. Please refresh the page.';
        this.loadingSeats = false;
      }
    });
  }

  getSeatNumber(row: string, seatNum: number): string {
    return `${row}${seatNum}`;
  }

  isSeatBooked(seat: string): boolean {
    return this.bookedSeats.includes(seat);
  }

  isSeatSelected(seat: string): boolean {
    return this.selectedSeats.includes(seat);
  }

  toggleSeat(seat: string): void {
    if (this.isSeatBooked(seat)) {
      return; // Can't select booked seats
    }

    const index = this.selectedSeats.indexOf(seat);
    if (index > -1) {
      // Deselect
      this.selectedSeats.splice(index, 1);
    } else {
      // Select (max 10 seats)
      if (this.selectedSeats.length < 10) {
        this.selectedSeats.push(seat);
      } else {
        alert('You can select maximum 10 seats at a time');
      }
    }
  }

  getSeatClass(seat: string): string {
    if (this.isSeatBooked(seat)) {
      return 'seat booked';
    } else if (this.isSeatSelected(seat)) {
      return 'seat selected';
    } else {
      return 'seat available';
    }
  }

  getTotalPrice(): number {
    return this.selectedSeats.length * this.pricePerSeat;
  }

  proceedToPayment(): void {
    if (this.selectedSeats.length === 0) {
      this.errorMessage = 'Please select at least one seat';
      return;
    }

    // For now, create booking directly
    this.confirmBooking();
  }

  confirmBooking(): void {
    const user = this.authService.getCurrentUser();
    if (!user || !user.id) {
      this.errorMessage = 'You must be logged in to book tickets';
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    // Re-fetch booked seats to check for race conditions
    this.bookingService.getBookedSeatsByShow(this.showId).subscribe({
      next: (currentlyBookedSeats) => {
        // Check if any of the selected seats are now booked
        const conflictingSeats = this.selectedSeats.filter(seat =>
          currentlyBookedSeats.includes(seat)
        );

        if (conflictingSeats.length > 0) {
          this.errorMessage = `Sorry, the following seats have just been booked by another user: ${conflictingSeats.join(', ')}. Please select different seats.`;
          this.loading = false;
          // Update booked seats and clear conflicting selections
          this.bookedSeats = currentlyBookedSeats;
          this.selectedSeats = this.selectedSeats.filter(seat =>
            !conflictingSeats.includes(seat)
          );
          return;
        }

        // Proceed with booking
        const booking = {
          movieId: this.movieId,
          movieTitle: this.movieTitle,
          userId: user.id!,  // Type assertion since we already checked it's not undefined
          userName: user.name,
          theaterId: this.theaterId,
          theaterName: this.theaterName,
          showId: this.showId,
          showTime: this.showTime,
          showDate: this.showDate,
          seats: this.selectedSeats,
          numberOfTickets: this.selectedSeats.length,
          basePrice: this.getTotalPrice(),
          couponCode: '',
          discount: 0,
          totalPrice: this.getTotalPrice(),
          bookingDate: new Date().toISOString(),
          status: 'confirmed' as 'confirmed' | 'cancelled' | 'pending',
          paymentStatus: 'pending' as 'paid' | 'pending' | 'failed' | 'refunded'  // Changed to pending
        };

        this.bookingService.createBooking(booking).subscribe({
          next: (response) => {
            this.successMessage = 'Booking successful!';
            this.loading = false;
            setTimeout(() => {
              this.router.navigate(['/bookings']);
            }, 2000);
          },
          error: (error) => {
            console.error('Booking error:', error);
            this.errorMessage = 'Failed to create booking';
            this.loading = false;
          }
        });
      },
      error: (error) => {
        console.error('Error validating seat availability:', error);
        this.errorMessage = 'Failed to validate seat availability. Please try again.';
        this.loading = false;
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/movie', this.movieId]);
  }
}
