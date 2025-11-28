import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { map } from 'rxjs/operators';

export interface User {
  id?: string;
  email: string;
  password: string;
  name: string;
  role: 'user' | 'admin';
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080';
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {
    const storedUser = localStorage.getItem('currentUser');
    if (storedUser) {
      this.currentUserSubject.next(JSON.parse(storedUser));
    }
  }

  login(email: string, password: string): Observable<boolean> {
    const formData = new URLSearchParams();
    formData.set('email', email);
    formData.set('password', password);

    return this.http.post<User>(`${this.apiUrl}/login`, formData.toString(), {
      headers: { 
        'Content-Type': 'application/x-www-form-urlencoded',
        'X-Requested-With': 'XMLHttpRequest'
      },
      withCredentials: true
    }).pipe(
      map((user: User) => {
        if (user && user.email) {
          // Login successful
          localStorage.setItem('currentUser', JSON.stringify(user));
          this.currentUserSubject.next(user);
          return true;
        }
        return false;
      })
    );
  }

  signup(user: User): Observable<User> {
    const formData = new URLSearchParams();
    formData.set('email', user.email);
    formData.set('password', user.password);
    formData.set('name', user.name);

    return this.http.post<User>(`${this.apiUrl}/signup`, formData.toString(), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    });
  }

  logout(): void {
    localStorage.removeItem('currentUser');
    this.currentUserSubject.next(null);
    // Call backend logout endpoint
    this.http.get(`${this.apiUrl}/logout`, { withCredentials: true }).subscribe();
  }

  isLoggedIn(): boolean {
    return this.currentUserSubject.value !== null;
  }

  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  isAdmin(): boolean {
    const user = this.getCurrentUser();
    return user !== null && user.role === 'admin';
  }

  hasRole(role: 'user' | 'admin'): boolean {
    const user = this.getCurrentUser();
    return user !== null && user.role === role;
  }
}
