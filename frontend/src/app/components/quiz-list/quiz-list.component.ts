import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { QuizService, Quiz } from '../../services/quiz.service';
import { UserService } from '../../services/user.service';

// Material Imports
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatChipsModule } from '@angular/material/chips';
import { MatDivider } from '@angular/material/divider';
import { MatSnackBar } from '@angular/material/snack-bar';
import { LeaderboardComponent } from '../leaderboard/leaderboard.component';
import { AudioService } from '../../services/audio-service.service';

@Component({
  selector: 'app-quiz-list',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatChipsModule,
    MatDivider,
    LeaderboardComponent
  ],
  templateUrl: './quiz-list.component.html',
  styleUrls: ['./quiz-list.component.scss']
})
export class QuizListComponent implements OnInit {

  quizzes: Quiz[] = [];
  loading = true;

  constructor(
    private quizService: QuizService,
    public userService: UserService, // Fontos a 'public', hogy a HTML-ben is elérjük
    private snackBar: MatSnackBar,
    private audioService: AudioService
  ) {}

  ngOnInit(): void {
    this.loadQuizzes();
  }

  loadQuizzes(): void {
    this.quizService.getQuizzes().subscribe({
      next: (data) => {
        this.quizzes = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Hiba a kvízek betöltésekor', err);
        this.loading = false;
      }
    });
  }

  onDeleteQuiz(id: number) {
    if (confirm('FIGYELEM! Ez a művelet a teljes kvízt és az összes kérdést törli. Biztosan folytatod?')) {
      this.quizService.deleteQuiz(id).subscribe({
        next: () => {
          this.quizzes = this.quizzes.filter(q => q.id !== id);
          this.snackBar.open('Kvíz sikeresen törölve', 'OK', { duration: 3000 });
        },
        error: (err) => {
          // Az Angular Interceptor vagy ez a blokk elkapja a backend 404/500-as hibáját
          this.snackBar.open('Hiba történt: ' + err.error.message, 'Bezárás');
        }
      });
    }
  }

  get isAdmin(): boolean {
    return this.userService.isAdmin();
  }

  selectedQuizForLeaderboard: any = null;

  openLeaderboard(quiz: any) {
    this.selectedQuizForLeaderboard = quiz;
  }

  closeLeaderboard() {
    this.selectedQuizForLeaderboard = null;
  }
  playStart() {
    this.audioService.playStart();
  }
}