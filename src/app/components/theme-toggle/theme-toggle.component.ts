import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ThemeService } from '../../services/theme.service';

@Component({
    selector: 'app-theme-toggle',
    standalone: true,
    imports: [CommonModule],
    templateUrl: './theme-toggle.component.html',
    styleUrls: ['./theme-toggle.component.css']
})
export class ThemeToggleComponent implements OnInit {
    isDark = false;

    constructor(private themeService: ThemeService) { }

    ngOnInit(): void {
        this.isDark = this.themeService.getCurrentTheme() === 'dark';
        this.themeService.getTheme$().subscribe(theme => {
            this.isDark = theme === 'dark';
        });
    }

    toggleTheme(): void {
        this.themeService.toggleTheme();
    }
}
