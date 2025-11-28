import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { BookingService, Booking } from '../../services/booking.service';
import { AuthService } from '../../services/auth.service';
import { PaymentService, PaymentDetails } from '../../services/payment.service';

@Component({
  selector: 'app-bookings',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './bookings.component.html',
  styleUrls: ['./bookings.component.css']
})
export class BookingsComponent implements OnInit {
  bookings: Booking[] = [];
  filteredBookings: Booking[] = [];
  paginatedBookings: Booking[] = [];
  showEditModal = false;
  showPaymentModal = false;
  selectedBooking: Booking | null = null;
  editedNumberOfTickets = 1;
  errorMessage = '';
  successMessage = '';

  // Search and Pagination
  searchTerm = '';
  currentPage = 1;
  itemsPerPage = 5;
  totalPages = 1;
  pages: number[] = [];

  // Payment form fields
  paymentMethod: 'credit_card' | 'debit_card' | 'upi' | 'netbanking' | 'wallet' = 'credit_card';
  cardNumber = '';
  cardHolder = '';
  expiryDate = '';
  cvv = '';
  upiId = '';
  processingPayment = false;

  constructor(
    private bookingService: BookingService,
    private authService: AuthService,
    private paymentService: PaymentService
  ) { }

  ngOnInit(): void {
    this.loadBookings();
  }

  loadBookings(): void {
    const user = this.authService.getCurrentUser();
    if (user && user.id) {
      this.bookingService.getUserBookings(user.id).subscribe({
        next: (bookings) => {
          console.log('Loaded bookings:', bookings);
          this.bookings = bookings;
          this.applyFilters();
        },
        error: (error) => {
          console.error('Error loading bookings:', error);
          this.errorMessage = 'Failed to load bookings';
        }
      });
    } else {
      console.warn('No user logged in or user has no ID');
      this.bookings = [];
      this.applyFilters();
    }
  }

  // Search functionality
  onSearch(): void {
    this.currentPage = 1; // Reset to first page when searching
    this.applyFilters();
  }

  // Apply search filter and pagination
  applyFilters(): void {
    // Filter bookings based on search term
    if (this.searchTerm.trim() === '') {
      this.filteredBookings = [...this.bookings];
    } else {
      const search = this.searchTerm.toLowerCase();
      this.filteredBookings = this.bookings.filter(booking =>
        booking.movieTitle.toLowerCase().includes(search) ||
        booking.bookingId?.toLowerCase().includes(search) ||
        booking.paymentStatus?.toLowerCase().includes(search) ||
        booking.status?.toLowerCase().includes(search)
      );
    }

    // Calculate pagination
    this.totalPages = Math.ceil(this.filteredBookings.length / this.itemsPerPage);
    this.pages = Array.from({ length: this.totalPages }, (_, i) => i + 1);

    // Apply pagination
    this.updatePaginatedBookings();
  }

  // Update the displayed bookings based on current page
  updatePaginatedBookings(): void {
    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    const endIndex = startIndex + this.itemsPerPage;
    this.paginatedBookings = this.filteredBookings.slice(startIndex, endIndex);
  }

  // Pagination controls
  goToPage(page: number): void {
    if (page >= 1 && page <= this.totalPages) {
      this.currentPage = page;
      this.updatePaginatedBookings();
    }
  }

  previousPage(): void {
    if (this.currentPage > 1) {
      this.currentPage--;
      this.updatePaginatedBookings();
    }
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages) {
      this.currentPage++;
      this.updatePaginatedBookings();
    }
  }

  changeItemsPerPage(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.itemsPerPage = parseInt(select.value, 10);
    this.currentPage = 1;
    this.applyFilters();
  }

  openEditModal(booking: Booking): void {
    this.selectedBooking = booking;
    this.editedNumberOfTickets = booking.numberOfTickets;
    this.showEditModal = true;
    this.errorMessage = '';
    this.successMessage = '';
  }

  closeEditModal(): void {
    this.showEditModal = false;
    this.selectedBooking = null;
  }

  updateBooking(): void {
    if (!this.selectedBooking || !this.selectedBooking.id) return;

    const updatedBooking: Booking = {
      ...this.selectedBooking,
      numberOfTickets: this.editedNumberOfTickets,
      totalPrice: (this.selectedBooking.totalPrice / this.selectedBooking.numberOfTickets) * this.editedNumberOfTickets
    };

    this.bookingService.updateBooking(this.selectedBooking.id, updatedBooking).subscribe({
      next: (booking) => {
        this.successMessage = 'Booking updated successfully!';
        this.loadBookings();
        setTimeout(() => {
          this.closeEditModal();
        }, 1000);
      },
      error: (error) => {
        console.error('Error updating booking:', error);
        this.errorMessage = 'Failed to update booking';
      }
    });
  }

  deleteBooking(booking: Booking): void {
    if (!booking.id) {
      console.error('Booking has no ID:', booking);
      this.errorMessage = 'Cannot delete booking: Invalid booking ID';
      return;
    }

    console.log('Deleting booking with ID:', booking.id);
    console.log('Current bookings before delete:', this.bookings.length);

    this.bookingService.deleteBooking(booking.id).subscribe({
      next: () => {
        console.log('Booking deleted successfully, reloading bookings...');
        this.successMessage = 'Booking cancelled successfully!';

        // Reload bookings after successful deletion
        this.loadBookings();

        setTimeout(() => {
          this.successMessage = '';
        }, 3000);
      },
      error: (error) => {
        console.error('Error deleting booking:', error);
        this.errorMessage = 'Failed to cancel booking. Please try again.';
        setTimeout(() => {
          this.errorMessage = '';
        }, 3000);
      }
    });
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
  }

  // Payment Modal Methods
  openPaymentModal(booking: Booking): void {
    this.selectedBooking = booking;
    this.showPaymentModal = true;
    this.errorMessage = '';
    this.successMessage = '';
    this.resetPaymentForm();
  }

  closePaymentModal(): void {
    this.showPaymentModal = false;
    this.selectedBooking = null;
    this.resetPaymentForm();
  }

  resetPaymentForm(): void {
    this.paymentMethod = 'credit_card';
    this.cardNumber = '';
    this.cardHolder = '';
    this.expiryDate = '';
    this.cvv = '';
    this.upiId = '';
    this.processingPayment = false;
  }

  processPayment(): void {
    if (!this.selectedBooking || !this.selectedBooking.id) return;

    // Validate based on payment method
    if (this.paymentMethod === 'credit_card' || this.paymentMethod === 'debit_card') {
      const validation = this.paymentService.validateCardDetails(this.cardNumber, this.expiryDate, this.cvv);
      if (!validation.valid) {
        this.errorMessage = validation.message;
        return;
      }
    } else if (this.paymentMethod === 'upi') {
      const validation = this.paymentService.validateUpiId(this.upiId);
      if (!validation.valid) {
        this.errorMessage = validation.message;
        return;
      }
    }

    this.processingPayment = true;
    this.errorMessage = '';

    const paymentDetails: PaymentDetails = {
      bookingId: this.selectedBooking.bookingId || this.selectedBooking.id,
      amount: this.selectedBooking.totalPrice,
      paymentMethod: this.paymentMethod,
      cardNumber: this.cardNumber,
      cardHolder: this.cardHolder,
      expiryDate: this.expiryDate,
      cvv: this.cvv,
      upiId: this.upiId
    };

    this.paymentService.processPayment(paymentDetails).subscribe({
      next: (response) => {
        if (response.success) {
          // Update booking status to paid
          const updatedBooking: Booking = {
            ...this.selectedBooking!,
            paymentStatus: 'paid',
            transactionId: response.transactionId
          };

          this.bookingService.updateBooking(this.selectedBooking!.id!, updatedBooking).subscribe({
            next: () => {
              this.successMessage = 'Payment successful! Your booking is now confirmed.';
              this.processingPayment = false;
              this.loadBookings();
              setTimeout(() => {
                this.closePaymentModal();
              }, 2000);
            },
            error: (error) => {
              console.error('Error updating booking:', error);
              this.errorMessage = 'Payment processed but failed to update booking status';
              this.processingPayment = false;
            }
          });
        } else {
          this.errorMessage = response.message;
          this.processingPayment = false;
        }
      },
      error: (error) => {
        console.error('Payment error:', error);
        this.errorMessage = 'Payment failed. Please try again.';
        this.processingPayment = false;
      }
    });
  }

  getConvenienceFee(): number {
    if (!this.selectedBooking) return 0;
    return this.paymentService.calculateConvenienceFee(this.selectedBooking.totalPrice, this.paymentMethod);
  }

  getTotalWithFee(): number {
    if (!this.selectedBooking) return 0;
    return this.selectedBooking.totalPrice + this.getConvenienceFee();
  }

  isPaymentPending(booking: Booking): boolean {
    return !booking.paymentStatus || booking.paymentStatus === 'pending';
  }

  trackByBookingId(index: number, booking: Booking): string {
    return booking.id || index.toString();
  }

  // Helper method for Math functions in template
  Math = Math;

  // Get Bootstrap badge class based on payment status
  getPaymentStatusClass(status?: string): string {
    switch (status) {
      case 'paid':
        return 'bg-success';
      case 'pending':
        return 'bg-warning text-dark';
      case 'failed':
        return 'bg-danger';
      case 'refunded':
        return 'bg-info';
      default:
        return 'bg-warning text-dark';
    }
  }

  // Get Bootstrap icon based on payment status
  getPaymentStatusIcon(status?: string): string {
    switch (status) {
      case 'paid':
        return 'bi-check-circle-fill';
      case 'pending':
        return 'bi-clock-fill';
      case 'failed':
        return 'bi-x-circle-fill';
      case 'refunded':
        return 'bi-arrow-counterclockwise';
      default:
        return 'bi-clock-fill';
    }
  }
}
