import { Component, OnInit, ViewChild, ElementRef, ChangeDetectionStrategy } from '@angular/core';
import { UserDetailsDTO, UserService } from '../../services/user.service';
import { MatCardModule } from '@angular/material/card';
import { CommonModule } from '@angular/common';
import { MatChipsModule } from '@angular/material/chips';
import { MatDivider } from '@angular/material/divider';
import { MatIcon, MatIconModule } from '@angular/material/icon';
import { MatSpinner } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { UsernameDialogComponent } from './username-dialog/username-dialog.component';
import { PasswordDialogComponent } from './password-dialog/password-dialog.component';
import { MatButtonModule } from '@angular/material/button';
import { QuizService } from '../../services/quiz.service';
import { MatExpansionModule } from '@angular/material/expansion';
import { Chart, registerables } from 'chart.js';
import { SettingsDialogComponent } from '../settings/settings.component';
Chart.register(...registerables);

@Component({
    selector: 'app-profile',
    imports: [MatExpansionModule, MatCardModule, CommonModule, MatChipsModule, MatCardModule, MatDivider, MatIconModule, MatSpinner, MatDialogModule, MatSnackBarModule, MatButtonModule],
    templateUrl: './profile.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrls: ['./profile.component.scss']
})
export class ProfileComponent {
  user: UserDetailsDTO | null = null;
  userQuizzes: any[] = []; // Ide jönnek a próbálkozások
  loading = true;
  @ViewChild('countChart') countChartCanvas!: ElementRef;
  @ViewChild('ratioChart') ratioChartCanvas!: ElementRef;

  constructor(private userService: UserService, private dialog: MatDialog, private snackBar: MatSnackBar) {}

  ngOnInit(): void {
    this.userService.getUserDetails().subscribe({
      next: (data) => {
        this.user = data;
        this.loadHistory();
      },
      error: (err) => {
        console.error('Hiba a profil adatok betöltésekor', err);
        this.loading = false;
      }
    });
  }
  loadHistory(): void {
    // Feltételezzük, hogy a UserService-ben vagy QuizService-ben van ilyen metódus
    this.userService.getMyQuizHistory().subscribe({
      next: (history) => {
        this.userQuizzes = history;
        this.loading = false;
        setTimeout(() => {
          if (this.countChartCanvas && this.ratioChartCanvas) {
            this.createCharts();
          } else {
            console.error("A canvas elemek nem találhatók a DOM-ban!");
          }
        }, 100);
      },
      error: () => this.loading = false
    });
  }
  openUsernameDialog() {
    const dialogRef = this.dialog.open(UsernameDialogComponent, {
      width: '350px',
      data: { currentUsername: this.user?.username }
    });

    dialogRef.afterClosed().subscribe(newName => {
      if (newName) {
        this.userService.changeUsername(newName).subscribe({
          next: () => {
            this.snackBar.open('Felhasználónév sikeresen módosítva!', 'OK', { duration: 3000 });
            this.ngOnInit(); // Adatok újratöltése
          },
          error: () => this.snackBar.open('Hiba történt!', 'OK', { duration: 3000 })
        });
      }
    });
  }

  openPasswordDialog() {
    const dialogRef = this.dialog.open(PasswordDialogComponent, { width: '400px' });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.userService.changePassword(result).subscribe({
          next: () => this.snackBar.open('Jelszó sikeresen módosítva!', 'OK', { duration: 3000 }),
          error: () => this.snackBar.open('A jelszavak nem egyeznek vagy hiba történt!', 'OK', { duration: 3000 })
        });
      }
    });
  }
  createCharts() {
    // Adatok előkészítése dátum szerint csoportosítva
    const stats = this.processData();

    // 1. Grafikon: Kitöltött kvízek száma
    new Chart(this.countChartCanvas.nativeElement, {
      type: 'line',
      data: {
        labels: stats.dates,
        datasets: [{
          label: 'Kitöltött kvízek',
          data: stats.counts,
          borderColor: '#3f51b5',
          backgroundColor: 'rgba(63, 81, 181, 0.2)',
          fill: true,
          tension: 0.3
        }]
      },
      options: { responsive: true, maintainAspectRatio: false }
    });

    // 2. Grafikon: Jó vs Rossz válaszok aránya
    new Chart(this.ratioChartCanvas.nativeElement, {
      type: 'bar',
      data: {
        labels: stats.dates,
        datasets: [
          {
            label: 'Jó válaszok',
            data: stats.corrects,
            backgroundColor: '#4caf50'
          },
          {
            label: 'Rossz válaszok',
            data: stats.wrongs,
            backgroundColor: '#f44336'
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        scales: { x: { stacked: true }, y: { stacked: true } }
      }
    });
  }

  private processData() {
    const dailyData: { [key: string]: { count: number, correct: number, wrong: number } } = {};

    // Időrendbe rakjuk az adatokat a grafikonhoz
    [...this.userQuizzes].reverse().forEach(q => {
      const date = new Date(q.completedAt).toLocaleDateString('hu-HU');
      if (!dailyData[date]) {
        dailyData[date] = { count: 0, correct: 0, wrong: 0 };
      }
      dailyData[date].count++;
      q.answers.forEach((a: any) => {
        if (a.correct) dailyData[date].correct++;
        else dailyData[date].wrong++;
      });
    });

    return {
      dates: Object.keys(dailyData),
      counts: Object.values(dailyData).map(d => d.count),
      corrects: Object.values(dailyData).map(d => d.correct),
      wrongs: Object.values(dailyData).map(d => d.wrong)
    };
  }
  openSettings(): void {
    this.dialog.open(SettingsDialogComponent, {
      width: '400px',
      autoFocus: false
    });
  }
}
