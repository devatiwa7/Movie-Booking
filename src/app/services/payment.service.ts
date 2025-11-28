import { Injectable } from '@angular/core';
import { Observable, of, throwError } from 'rxjs';
import { delay, map } from 'rxjs/operators';

export interface PaymentDetails {
  bookingId: string;
  amount: number;
  paymentMethod: 'credit_card' | 'debit_card' | 'upi' | 'netbanking' | 'wallet';
  cardNumber?: string;
  cardHolder?: string;
  expiryDate?: string;
  cvv?: string;
  upiId?: string;
}

export interface PaymentResponse {
  success: boolean;
  transactionId?: string;
  message: string;
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  constructor() {}

  // Process payment (simulated)
  processPayment(paymentDetails: PaymentDetails): Observable<PaymentResponse> {
    // Simulate API call with delay
    return of(paymentDetails).pipe(
      delay(2000), // Simulate network delay
      map(details => {
        // Simulate random payment success/failure (90% success rate)
        const isSuccess = Math.random() > 0.1;

        if (isSuccess) {
          return {
            success: true,
            transactionId: this.generateTransactionId(),
            message: 'Payment successful! Your booking is confirmed.',
            timestamp: new Date().toISOString()
          };
        } else {
          return {
            success: false,
            message: 'Payment failed. Please try again or use a different payment method.',
            timestamp: new Date().toISOString()
          };
        }
      })
    );
  }

  // Validate card details
  validateCardDetails(cardNumber: string, expiryDate: string, cvv: string): {
    valid: boolean;
    message: string;
  } {
    // Basic validation
    if (!cardNumber || cardNumber.replace(/\s/g, '').length !== 16) {
      return {
        valid: false,
        message: 'Invalid card number. Must be 16 digits.'
      };
    }

    if (!expiryDate || !/^\d{2}\/\d{2}$/.test(expiryDate)) {
      return {
        valid: false,
        message: 'Invalid expiry date. Format: MM/YY'
      };
    }

    const [month, year] = expiryDate.split('/').map(Number);
    const currentDate = new Date();
    const currentYear = currentDate.getFullYear() % 100;
    const currentMonth = currentDate.getMonth() + 1;

    if (year < currentYear || (year === currentYear && month < currentMonth)) {
      return {
        valid: false,
        message: 'Card has expired.'
      };
    }

    if (!cvv || cvv.length !== 3) {
      return {
        valid: false,
        message: 'Invalid CVV. Must be 3 digits.'
      };
    }

    return {
      valid: true,
      message: 'Card details are valid.'
    };
  }

  // Validate UPI ID
  validateUpiId(upiId: string): { valid: boolean; message: string; } {
    const upiRegex = /^[a-zA-Z0-9.\-_]{2,256}@[a-zA-Z]{2,64}$/;
    
    if (!upiId || !upiRegex.test(upiId)) {
      return {
        valid: false,
        message: 'Invalid UPI ID format.'
      };
    }

    return {
      valid: true,
      message: 'UPI ID is valid.'
    };
  }

  // Process refund (for cancellations)
  processRefund(bookingId: string, amount: number): Observable<PaymentResponse> {
    return of({ bookingId, amount }).pipe(
      delay(1500),
      map(() => ({
        success: true,
        transactionId: this.generateTransactionId(),
        message: `Refund of ₹${amount} has been initiated. It will be credited within 5-7 business days.`,
        timestamp: new Date().toISOString()
      }))
    );
  }

  // Generate random transaction ID
  private generateTransactionId(): string {
    const timestamp = Date.now();
    const random = Math.floor(Math.random() * 10000);
    return `TXN${timestamp}${random}`;
  }

  // Calculate convenience fee
  calculateConvenienceFee(amount: number, paymentMethod: string): number {
    let feePercentage = 0;

    switch (paymentMethod) {
      case 'credit_card':
        feePercentage = 2;
        break;
      case 'debit_card':
        feePercentage = 1.5;
        break;
      case 'upi':
        feePercentage = 0;
        break;
      case 'netbanking':
        feePercentage = 1;
        break;
      case 'wallet':
        feePercentage = 0.5;
        break;
      default:
        feePercentage = 1.5;
    }

    return Math.round((amount * feePercentage) / 100);
  }
}
