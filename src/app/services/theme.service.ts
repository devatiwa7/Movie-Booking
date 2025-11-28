import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ThemeService {
  private readonly THEME_KEY = 'movie-booking-theme';
  private currentTheme$ = new BehaviorSubject<'light' | 'dark'>('dark');

  constructor() {
    this.initializeTheme();
  }

  private initializeTheme(): void {
    // Check localStorage for saved theme preference
    const savedTheme = localStorage.getItem(this.THEME_KEY) as 'light' | 'dark';
    
    // If no saved theme, check system preference
    if (!savedTheme) {
      const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
      const theme = prefersDark ? 'dark' : 'light';
      this.setTheme(theme);
    } else {
      this.setTheme(savedTheme);
    }
  }

  getTheme$(): Observable<'light' | 'dark'> {
    return this.currentTheme$.asObservable();
  }

  getCurrentTheme(): 'light' | 'dark' {
    return this.currentTheme$.value;
  }

  toggleTheme(): void {
    const newTheme = this.currentTheme$.value === 'light' ? 'dark' : 'light';
    this.setTheme(newTheme);
  }

  setTheme(theme: 'light' | 'dark'): void {
    this.currentTheme$.next(theme);
    localStorage.setItem(this.THEME_KEY, theme);
    document.documentElement.setAttribute('data-theme', theme);
  }
}
