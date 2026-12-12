import { Component, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { QuizService, AnswerCheckDTO } from '../../services/quiz.service';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatRadioModule } from '@angular/material/radio';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatIconModule } from '@angular/material/icon';
import { AudioService } from '../../services/audio-service.service';

export interface FinishQuizDTO {
  attemptId: number;
  quizTitle: string;
  totalScore: number;
  totalQuestions: number;
  percentage: number;
  completedAt: string; // ISO dátum string
  feedbackMessage: string;
  rank: number;
}

@Component({
    selector: 'app-quiz-play',
    imports: [
        CommonModule, RouterModule, FormsModule, MatCardModule, MatButtonModule,
        MatRadioModule, MatCheckboxModule, MatInputModule, MatProgressBarModule,
        MatSnackBarModule, MatIconModule
    ],
    templateUrl: './play-quiz.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrls: ['./play-quiz.component.scss']
})
export class PlayQuizComponent implements OnInit {
  questions: any[] = [];
  currentIndex = 0;
  attemptId!: number; // A backendtől kapott azonosító
  score = 0;
  isFinished = false;
  loading = true;
  finalResult: FinishQuizDTO | null = null;

  // Válaszmezők
  selectedSingleChoice: number | null = null;
  selectedMultipleChoices: number[] = [];
  shortAnswerText: string = '';

  savedAnswers: any[] = [];
  answeredQuestionIds: Set<number> = new Set();

  constructor(
    private route: ActivatedRoute,
    private quizService: QuizService,
    private snackBar: MatSnackBar,
    private audioService: AudioService,
  ) {}

  ngOnInit(): void {
    const quizId = +this.route.snapshot.paramMap.get('id')!;
    this.loadGame(quizId);
  }

  loadGame(quizId: number) {
    this.quizService.startAndGetQuestions(quizId).subscribe({
      next: (response: any) => {
        this.questions = response.playQuestions;
        this.attemptId = response.attemptId;
        this.savedAnswers = response.savedAnswers || []; // Mentett válaszok kinyerése
        
        // 1. Megjelöljük, melyik kérdésekre van már válasz
        this.answeredQuestionIds = new Set(this.savedAnswers.map(a => a.questionId));
        
        // 2. Pontszám beállítása (ha a backend nem adná vissza, itt is kiolvashatjuk a helyes válaszok számát, 
        // de jobb ha a backend 'score'-t használunk, ha van)
        this.score = response.score
        // 3. Megkeressük az első meg nem válaszolt kérdést
        this.findFirstUnanswered();
        
        this.loading = false;
      },
      error: () => this.snackBar.open('Hiba a játék indításakor!', 'OK')
    });
  }

  private findFirstUnanswered() {
    const firstUnansweredIndex = this.questions.findIndex(q => !this.answeredQuestionIds.has(q.id));
    
    if (firstUnansweredIndex !== -1) {
      this.currentIndex = firstUnansweredIndex;
    } else {
      // Ha minden kérdés meg van válaszolva, de nincs lezárva a kvíz
      this.finishGame();
    }
  }

  submitAnswer() {
    const currentQ = this.questions[this.currentIndex];
    const isLastQuestion = this.currentIndex === this.questions.length - 1;
    // Ha valahogy mégis rányomna egy már megválaszolt kérdésre
    if (this.answeredQuestionIds.has(currentQ.id)) {
      this.nextStep();
      return;
    }

    const dto: AnswerCheckDTO = {
      questionId: currentQ.id,
      choiceIds: currentQ.quizQuestionType === 'SHORT_ANSWER' ? [] : 
                 (currentQ.quizQuestionType === 'SINGLE_CHOICE' ? [this.selectedSingleChoice!] : this.selectedMultipleChoices),
      shortAnswer: this.shortAnswerText
    };

    this.quizService.validateAndSave(this.attemptId, dto).subscribe(isCorrect => {
      if (isCorrect) this.score++;
      
      this.answeredQuestionIds.add(currentQ.id); // Hozzáadjuk a lezártakhoz
      this.snackBar.open(isCorrect ? 'Helyes! ✨' : 'Sajnos nem jó. ❌', 'OK', { duration: 1000 });
      if (!isLastQuestion) {
        if (isCorrect) {
          this.audioService.playCorrect();
        } else {
          this.audioService.playWrong();
        }
      }
      this.nextStep();
    });
  }

  nextStep() {
    this.resetInputs();
    
    // Megkeressük a következő olyat, ami nincs megválaszolva
    let nextIndex = this.currentIndex + 1;
    while (nextIndex < this.questions.length && this.answeredQuestionIds.has(this.questions[nextIndex].id)) {
      nextIndex++;
    }

    if (nextIndex < this.questions.length) {
      this.currentIndex = nextIndex;
    } else {
      // Ellenőrizzük, maradt-e bárhol megválaszolatlan (pl. ha a user visszaugrott egy korábbira)
      const totalUnanswered = this.questions.filter(q => !this.answeredQuestionIds.has(q.id)).length;
      if (totalUnanswered === 0) {
        this.finishGame();
      } else {
        this.findFirstUnanswered(); // Visszaugrik az elején felejtett kérdésre
      }
    }
  }

  finishGame() {
    const quizId = +this.route.snapshot.paramMap.get('id')!;
    this.quizService.finishAttempt(this.attemptId).subscribe({
      next: (attempt) => {
        this.finalResult = attempt;
        this.isFinished = true;
        this.audioService.playResult(attempt.percentage);
        localStorage.removeItem(`quiz_attempt_${quizId}`);
      },
      error: () => this.snackBar.open('Hiba a kvíz lezárásakor!', 'OK')
    });
  }

  private resetInputs() {
    this.selectedSingleChoice = null;
    this.selectedMultipleChoices = [];
    this.shortAnswerText = '';
  }

  get currentQuestion() { return this.questions[this.currentIndex]; }
  onToggleCheckbox(id: number, checked: boolean) {
    if (checked) this.selectedMultipleChoices.push(id);
    else this.selectedMultipleChoices = this.selectedMultipleChoices.filter(x => x !== id);
  }

  isButtonDisabled(): boolean {
    if (!this.currentQuestion) return true;
    
    // Itt is quizQuestionType-ot kell használni!
    const type = this.currentQuestion.quizQuestionType;
    
    switch (type) {
      case 'SINGLE_CHOICE': return this.selectedSingleChoice === null;
      case 'MULTIPLE_CHOICE': return this.selectedMultipleChoices.length === 0;
      case 'SHORT_ANSWER': return !this.shortAnswerText || this.shortAnswerText.trim() === '';
      default: return true;
    }
  }
}