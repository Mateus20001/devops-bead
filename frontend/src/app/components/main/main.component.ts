import { Component, OnDestroy, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { MatChip, MatChipsModule } from '@angular/material/chips';
import { PopularQuizDTO, QuizService } from '../../services/quiz.service';
import { Router } from '@angular/router';
import { MatIcon, MatIconModule } from '@angular/material/icon';

import { MatCardModule } from '@angular/material/card';
import { MatDivider } from '@angular/material/divider';
import { MatButton, MatButtonModule } from '@angular/material/button';

@Component({
    selector: 'app-main',
    imports: [MatChipsModule, MatIcon, MatCardModule, MatDivider, MatIconModule, MatButtonModule, MatButton],
    templateUrl: './main.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrls: ['./main.component.scss']
})
export class MainComponent implements OnInit, OnDestroy {
  popularQuizzes: PopularQuizDTO[] = [];
  currentIndex = 0;
  autoPlayInterval: any;

  constructor(private quizService: QuizService, private router: Router) {}

  ngOnInit(): void {
    this.quizService.getPopularQuizzes().subscribe({
      next: (data) => {
        this.popularQuizzes = data;
        this.startAutoPlay();
      },
      error: (err) => console.error('Hiba a népszerű kvízek betöltésekor', err)
    });
  }

  startAutoPlay() {
    this.autoPlayInterval = setInterval(() => {
      this.nextSlide();
    }, 5000); // 5 másodpercenként vált
  }


  // Segédmetódus az időzítő újraindításához
  resetTimer() {
    if (this.autoPlayInterval) {
      clearInterval(this.autoPlayInterval);
    }
    this.startAutoPlay();
  }

  nextSlide() {
    this.currentIndex = (this.currentIndex + 1) % this.popularQuizzes.length;
    this.resetTimer(); // Resetelünk, ha manuálisan váltottak
  }

  prevSlide() {
    this.currentIndex = (this.currentIndex === 0) ? 
      this.popularQuizzes.length - 1 : this.currentIndex - 1;
    this.resetTimer(); // Resetelünk
  }
  
  selectSlide(index: number) {
    this.currentIndex = index;
  }

  navigateToQuiz(id: number) {
    // A kvízek oldalra navigálunk és az adott kvízhez görgetünk
    this.router.navigate(['/quizzes'], { fragment: 'quiz-' + id });
  }

  ngOnDestroy(): void {
    if (this.autoPlayInterval) {
      clearInterval(this.autoPlayInterval);
    }
  }
}