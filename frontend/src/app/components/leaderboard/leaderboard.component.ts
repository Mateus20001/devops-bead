import { Component, Input, Output, EventEmitter, OnChanges, SimpleChanges, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { QuizService, QuizLeaderboard } from '../../services/quiz.service';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import { trigger, state, style, animate, transition } from '@angular/animations';

@Component({
    selector: 'app-leaderboard',
    imports: [CommonModule, MatIconModule, MatButtonModule, MatProgressSpinnerModule, MatDividerModule],
    templateUrl: './leaderboard.component.html',
    styleUrls: ['./leaderboard.component.scss'],
    changeDetection: ChangeDetectionStrategy.Eager,
    animations: [
        trigger('slideInOut', [
            transition(':enter', [
                style({ transform: 'translateX(100%)' }),
                animate('300ms ease-out', style({ transform: 'translateX(0)' }))
            ]),
            transition(':leave', [
                animate('300ms ease-in', style({ transform: 'translateX(100%)' }))
            ])
        ]),
        trigger('fadeIn', [
            transition(':enter', [
                style({ opacity: 0 }),
                animate('200ms', style({ opacity: 1 }))
            ]),
            transition(':leave', [
                animate('200ms', style({ opacity: 0 }))
            ])
        ])
    ]
})
export class LeaderboardComponent implements OnChanges {
  @Input() quizId: number | null = null;
  @Input() quizTitle: string = '';
  @Output() close = new EventEmitter<void>();

  leaderboardData: QuizLeaderboard[] = [];
  loading = false;

  constructor(private quizService: QuizService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['quizId'] && this.quizId) {
      this.loadData();
    }
  }

  loadData() {
    if (!this.quizId) return;
    this.loading = true;
    this.quizService.getLeaderboard(this.quizId).subscribe({
      next: (data) => {
        this.leaderboardData = data;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  onClose() {
    this.close.emit();
  }
}