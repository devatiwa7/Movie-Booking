import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

export interface Coupon {
  id?: string;
  code: string;
  description: string;
  discountType: 'percentage' | 'fixed';
  discountValue: number;
  minAmount: number;
  maxDiscount: number;
  validFrom: string;
  validTo: string;
  isActive: boolean;
}

@Injectable({
  providedIn: 'root'
})
export class CouponService {
  private apiUrl = 'http://localhost:8080/api/coupons';

  constructor(private http: HttpClient) {}

  // Get all coupons (READ)
  getCoupons(): Observable<Coupon[]> {
    return this.http.get<Coupon[]>(this.apiUrl);
  }

  // Get active coupons (READ)
  getActiveCoupons(): Observable<Coupon[]> {
    return this.http.get<Coupon[]>(`${this.apiUrl}?isActive=true`);
  }

  // Get coupon by code (READ)
  getCouponByCode(code: string): Observable<Coupon | null> {
    return this.http.get<Coupon>(`${this.apiUrl}?code=${code}`).pipe(
      map(coupon => coupon)
    );
  }

  // Validate and apply coupon
  validateCoupon(code: string, amount: number): Observable<{
    valid: boolean;
    discount: number;
    message: string;
    coupon?: Coupon;
  }> {
    return this.getCouponByCode(code).pipe(
      map(coupon => {
        if (!coupon) {
          return {
            valid: false,
            discount: 0,
            message: 'Invalid coupon code'
          };
        }

        if (!coupon.isActive) {
          return {
            valid: false,
            discount: 0,
            message: 'This coupon is no longer active'
          };
        }

        const today = new Date();
        const validFrom = new Date(coupon.validFrom);
        const validTo = new Date(coupon.validTo);

        if (today < validFrom || today > validTo) {
          return {
            valid: false,
            discount: 0,
            message: 'This coupon has expired or is not yet valid'
          };
        }

        if (amount < coupon.minAmount) {
          return {
            valid: false,
            discount: 0,
            message: `Minimum booking amount should be ₹${coupon.minAmount}`
          };
        }

        let discount = 0;
        if (coupon.discountType === 'percentage') {
          discount = (amount * coupon.discountValue) / 100;
          discount = Math.min(discount, coupon.maxDiscount);
        } else {
          discount = coupon.discountValue;
        }

        return {
          valid: true,
          discount: Math.round(discount),
          message: `Coupon applied! You saved ₹${Math.round(discount)}`,
          coupon
        };
      })
    );
  }

  // Create coupon (CREATE) - Admin only
  createCoupon(coupon: Coupon): Observable<Coupon> {
    return this.http.post<Coupon>(this.apiUrl, coupon);
  }

  // Update coupon (UPDATE) - Admin only
  updateCoupon(id: string, coupon: Coupon): Observable<Coupon> {
    return this.http.put<Coupon>(`${this.apiUrl}/${id}`, coupon);
  }

  // Delete coupon (DELETE) - Admin only
  deleteCoupon(id: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
