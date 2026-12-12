import { Component, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, FormArray, ReactiveFormsModule, Validators } from '@angular/forms';
import { QuizService, Quiz, Question } from '../../services/quiz.service';

// Material Imports
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatDividerModule } from '@angular/material/divider';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatListModule } from '@angular/material/list';
import { MatChipsModule } from '@angular/material/chips';

@Component({
    selector: 'app-add-quiz',
    imports: [
        CommonModule,
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        MatButtonModule,
        MatSelectModule,
        MatCheckboxModule,
        MatCardModule,
        MatIconModule,
        MatDividerModule,
        MatSnackBarModule,
        MatListModule,
        MatChipsModule
    ],
    templateUrl: './add-quiz.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrls: ['./add-quiz.component.scss']
})
export class AddQuizComponent implements OnInit {
  quizForm: FormGroup;
  questionForm: FormGroup;
  
  // Képek tárolása Base64 formátumban
  quizImageData: string | null = null;
  questionImageData: string | null = null;

  quizId: number | null = null;
  isEditMode = false;
  editingQuestionId: number | null = null;
  createdQuiz: Quiz | null = null;
  addedQuestions: Question[] = [];

  constructor(
    private fb: FormBuilder, 
    private quizService: QuizService,
    private route: ActivatedRoute,
    private router: Router,
    private snackBar: MatSnackBar
  ) {
    // Kvíz alapadatok form
    this.quizForm = this.fb.group({
      title: ['', [Validators.required, Validators.minLength(3)]],
      description: ['', Validators.required]
    });

    // Új kérdés hozzáadása form
    this.questionForm = this.fb.group({
      question: ['', Validators.required],
      questionType: ['SINGLE_CHOICE', Validators.required],
      choices: this.fb.array([])
    });

    this.questionForm.get('questionType')?.valueChanges.subscribe(type => {
      this.handleTypeChange(type);
    });
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.quizId = +idParam;
      this.isEditMode = true;
      this.loadQuizData();
    }
  }

  loadQuizData(): void {
    if (this.quizId) {
      this.quizService.getQuizById(this.quizId).subscribe({
        next: (quiz) => {
          this.createdQuiz = quiz;
          this.quizImageData = quiz.imageData || null; // Kvíz képének betöltése
          this.quizForm.patchValue({
            title: quiz.title,
            description: quiz.description
          });
          this.loadQuestions();
        },
        error: () => this.snackBar.open('Hiba a kvíz betöltésekor!', 'OK')
      });
    }
  }

  loadQuestions(): void {
    if (this.quizId) {
      this.quizService.getQuizQuestions(this.quizId).subscribe(
        questions => this.addedQuestions = questions
      );
    }
  }

  // KÉP KEZELÉS LOGIKA
  onFileSelected(event: any, target: 'quiz' | 'question') {
    const file: File = event.target.files[0];
    if (file) {
      if (file.size > 2 * 1024 * 1024) { // 2MB limit
        this.snackBar.open('A kép túl nagy! Max 2MB megengedett.', 'OK');
        return;
      }

      const reader = new FileReader();
      reader.onload = () => {
        const base64String = reader.result as string;
        if (target === 'quiz') {
          this.quizImageData = base64String;
        } else {
          this.questionImageData = base64String;
        }
      };
      reader.readAsDataURL(file);
    }
  }

  removeImage(target: 'quiz' | 'question') {
    if (target === 'quiz') {
      this.quizImageData = null;
    } else {
      this.questionImageData = null;
    }
  }

  // KVÍZ MENTÉSE (Létrehozás vagy Frissítés)
  saveQuizDetails(): void {
    if (this.quizForm.valid) {
      const payload = {
        ...this.quizForm.value,
        imageData: this.quizImageData
      };

      if (this.isEditMode && this.quizId) {
        this.quizService.updateQuiz(this.quizId, payload).subscribe({
          next: () => this.snackBar.open('Kvíz adatai frissítve!', 'OK', { duration: 2000 }),
          error: () => this.snackBar.open('Hiba a frissítéskor!', 'OK')
        });
      } else {
        this.quizService.createQuiz(payload).subscribe({
          next: (res) => {
            this.createdQuiz = res;
            this.quizId = res.id!;
            this.snackBar.open('Kvíz váza létrehozva! Most adj hozzá kérdéseket.', 'OK', { duration: 3000 });
          },
          error: () => this.snackBar.open('Hiba a létrehozáskor!', 'OK')
        });
      }
    }
  }

  // KÉRDÉS KEZELÉS
  get choices() {
    return this.questionForm.get('choices') as FormArray;
  }

  addChoice(): void {
    this.choices.push(this.fb.group({
      answer: ['', Validators.required],
      correct: [false]
    }));
  }

  removeChoice(index: number): void {
    this.choices.removeAt(index);
  }

  submitQuestion(): void {
    if (this.questionForm.valid && this.quizId) {
      const questionPayload = {
        ...this.questionForm.getRawValue(),
        imageData: this.questionImageData // Kérdéshez tartozó kép küldése
      };

      if (this.editingQuestionId) {
        // UPDATE meglévő kérdés
        this.quizService.updateQuestion(this.editingQuestionId, questionPayload).subscribe({
          next: () => {
            this.snackBar.open('Kérdés frissítve!', 'OK', { duration: 2000 });
            this.resetQuestionForm();
          },
          error: (err) => this.snackBar.open('Hiba: ' + err.error.message, 'OK')
        });
      } else {
        // CREATE új kérdés
        this.quizService.addQuestion(this.quizId, questionPayload).subscribe({
          next: () => {
            this.snackBar.open('Kérdés hozzáadva!', 'OK', { duration: 2000 });
            this.resetQuestionForm();
          }
        });
      }
    }
  }

  resetQuestionForm() {
    this.editingQuestionId = null;
    this.questionImageData = null;
    this.questionForm.reset({ questionType: 'SINGLE_CHOICE' });
    this.choices.clear();
    this.loadQuestions();
  }

  editQuestion(question: Question) {
    this.editingQuestionId = question.id!;
    this.questionImageData = question.imageData || null; // Kép betöltése a formba
    
    this.questionForm.patchValue({
      question: question.question,
      questionType: question.questionType
    });

    this.choices.clear();
    question.choices.forEach(c => {
      this.choices.push(this.fb.group({
        answer: [c.answer, Validators.required],
        correct: [c.correct]
      }));
    });

    window.scrollTo({ top: 500, behavior: 'smooth' });
  }

  cancelEdit(): void {
    this.editingQuestionId = null;
    this.questionImageData = null;
    this.questionForm.reset({ questionType: 'SINGLE_CHOICE' });
    this.choices.clear();
    this.snackBar.open('Visszaváltva új kérdés hozzáadásához', 'OK', { duration: 2000 });
  }

  deleteQuestion(qId: number | undefined): void {
    if (qId && confirm('Biztosan törlöd ezt a kérdést?')) {
      this.quizService.deleteQuestion(qId).subscribe(() => {
        this.loadQuestions();
        this.snackBar.open('Kérdés törölve', 'OK');
      });
    }
  }

  handleTypeChange(type: string) {
    this.choices.clear();
    if (type === 'SHORT_ANSWER') {
      this.choices.push(this.fb.group({
        answer: ['', Validators.required],
        correct: [{ value: true, disabled: true }]
      }));
    } else {
      this.addChoice();
    }
  }

  onCheckChange(index: number) {
    if (this.questionForm.get('questionType')?.value === 'SINGLE_CHOICE') {
      this.choices.controls.forEach((control, i) => {
        if (i !== index) {
          control.get('correct')?.setValue(false);
        }
      });
    }
  }

  getChipClass(type: string): string {
    switch (type) {
      case 'SHORT_ANSWER': return 'chip-blue';
      case 'SINGLE_CHOICE': return 'chip-green';
      case 'MULTIPLE_CHOICE': return 'chip-purple';
      default: return '';
    }
  }

  goBack(): void {
    this.router.navigate(['/quizzes']);
  }
}