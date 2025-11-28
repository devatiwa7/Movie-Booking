import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { forkJoin } from 'rxjs';
import { MovieService, Movie } from '../../services/movie.service';
import { TheaterService, Theater } from '../../services/theater.service';
import { ShowService, Show } from '../../services/show.service';

interface ShowWithTheater extends Show {
  theater?: Theater;
}

@Component({
  selector: 'app-movie-details',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './movie-details.component.html',
  styleUrls: ['./movie-details.component.css']
})
export class MovieDetailsComponent implements OnInit {
  movie: Movie | null = null;
  shows: ShowWithTheater[] = [];
  theaters: Theater[] = [];
  loading = true;
  errorMessage = '';
  
  selectedDate: string = '';
  availableDates: string[] = [];
  groupedShows: Map<string, ShowWithTheater[]> = new Map();

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private movieService: MovieService,
    private theaterService: TheaterService,
    private showService: ShowService,
    private sanitizer: DomSanitizer
  ) {}

  ngOnInit(): void {
    const movieId = this.route.snapshot.paramMap.get('id');
    if (movieId) {
      this.loadMovieDetails(movieId);
    }
  }

  loadMovieDetails(movieId: string): void {
    this.loading = true;
    
    // Load movie, theaters, and shows in parallel
    forkJoin({
      movie: this.movieService.getMovie(movieId),
      theaters: this.theaterService.getTheaters(),
      shows: this.showService.getShowsByMovie(movieId)
    }).subscribe({
      next: ({ movie, theaters, shows }) => {
        // Parse cast if it's a string
        if (movie.cast && typeof movie.cast === 'string') {
          try {
            movie.cast = JSON.parse(movie.cast as any);
          } catch (e) {
            movie.cast = [];
          }
        }
        
        this.movie = movie;
        this.theaters = theaters;
        
        // Enrich shows with theater information
        this.shows = shows.map(show => {
          const theater = theaters.find(t => t.id === show.theaterId);
          return { ...show, theater };
        });

        // Extract unique dates
        this.availableDates = [...new Set(shows.map(s => s.showDate))].sort();
        
        // Select first date by default
        if (this.availableDates.length > 0) {
          this.selectedDate = this.availableDates[0];
          this.filterShowsByDate();
        }

        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading movie details:', error);
        this.errorMessage = 'Failed to load movie details';
        this.loading = false;
      }
    });
  }

  filterShowsByDate(): void {
    this.groupedShows.clear();
    
    const filteredShows = this.shows.filter(show => show.showDate === this.selectedDate);
    
    // Group shows by theater
    filteredShows.forEach(show => {
      const theaterName = show.theater?.name || 'Unknown Theater';
      
      if (!this.groupedShows.has(theaterName)) {
        this.groupedShows.set(theaterName, []);
      }
      
      this.groupedShows.get(theaterName)?.push(show);
    });
  }

  selectDate(date: string): void {
    this.selectedDate = date;
    this.filterShowsByDate();
  }

  selectShow(show: ShowWithTheater): void {
    if (show.availableSeats === 0) {
      alert('This show is fully booked!');
      return;
    }
    
    // Navigate to seat selection
    this.router.navigate(['/seats', show.id], {
      queryParams: {
        movieId: this.movie?.id,
        movieTitle: this.movie?.title,
        theaterId: show.theaterId,
        theaterName: show.theater?.name,
        showTime: show.showTime,
        showDate: show.showDate
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/home']);
  }

  getYouTubeEmbedUrl(url: string): SafeResourceUrl {
    const videoId = url.split('v=')[1]?.split('&')[0] || url.split('/').pop();
    const embedUrl = `https://www.youtube.com/embed/${videoId}`;
    return this.sanitizer.bypassSecurityTrustResourceUrl(embedUrl);
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    const today = new Date();
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);

    if (date.toDateString() === today.toDateString()) {
      return 'Today';
    } else if (date.toDateString() === tomorrow.toDateString()) {
      return 'Tomorrow';
    } else {
      return date.toLocaleDateString('en-US', { 
        weekday: 'short', 
        month: 'short', 
        day: 'numeric' 
      });
    }
  }

  getTheaterKeys(): string[] {
    return Array.from(this.groupedShows.keys());
  }

  getCastString(): string {
    if (!this.movie || !this.movie.cast) {
      return '';
    }
    if (Array.isArray(this.movie.cast)) {
      return this.movie.cast.join(', ');
    }
    return String(this.movie.cast);
  }
}
