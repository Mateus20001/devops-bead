import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Quiz {
  id?: number;
  title: string;
  description: string;
  authorName?: string;
  imageData?: string; // Base64 kép adat
  started?: boolean;
}

export interface Choice {
  answer: string;
  correct: boolean;
}

export interface Question {
  id? : number;
  question: string;
  questionType: 'SINGLE_CHOICE' | 'MULTIPLE_CHOICE' | 'SHORT_ANSWER';
  choices: Choice[];
  imageData?: string; // Base64 kép adat
}

export interface AnswerCheckDTO {
  questionId: number;
  choiceIds?: number[];    // SINGLE/MULTIPLE esetén
  shortAnswer?: string;    // SHORT_ANSWER esetén
}

export interface SavedAnswerDTO {
  questionId: number;
  shortAnswer?: string;
  selectedChoiceIds?: number[];
}

export interface QuizStartResponse {
  attemptId: number;
  playQuestions: any[]; // PlayQuestionDTO tömb
  savedAnswers: SavedAnswerDTO[];
  score: number;
}
export interface PopularQuizDTO {
  id: number;
  title: string;
  creatorName: string;
  imageData: string;
  uniqueParticipants: number;
}
export interface QuizLeaderboard {
  username: string;
  topScore: number;
}


@Injectable({
  providedIn: 'root'
})
export class QuizService {
  private apiUrl = 'http://localhost:8080/api/quizzes';

  constructor(private http: HttpClient) {}

  // 1. Kvíz váz létrehozása
  createQuiz(quiz: { title: string; description: string }): Observable<Quiz> {
    return this.http.post<Quiz>(this.apiUrl, quiz);
  }

  // 2. Kérdés hozzáadása egy meglévő kvízhez
  addQuestion(quizId: number, question: Question): Observable<any> {
    return this.http.post(`${this.apiUrl}/${quizId}/questions`, question);
  }

  // 3. Összes kvíz lekérése
  getQuizzes(): Observable<Quiz[]> {
    return this.http.get<Quiz[]>(this.apiUrl);
  }

  // quiz.service.ts
  getQuizQuestions(quizId: number): Observable<Question[]> {
    return this.http.get<Question[]>(`${this.apiUrl}/${quizId}/questions`);
  }

  // quiz.service.ts
  updateQuiz(id: number, quiz: { title: string; description: string }): Observable<Quiz> {
    return this.http.put<Quiz>(`${this.apiUrl}/${id}`, quiz);
  }

  deleteQuestion(questionId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/questions/${questionId}`);
  }

  getQuizById(id: number): Observable<Quiz> {
    return this.http.get<Quiz>(`${this.apiUrl}/${id}`);
  }

  deleteQuiz(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  updateQuestion(questionId: number, question: Question): Observable<Question> {
    return this.http.put<Question>(`${this.apiUrl}/questions/${questionId}`, question);
  }

  getQuestionsForPlay(quizId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/${quizId}/play`);
  }

  // Válasz beküldése validálásra
  validateAnswer(answerDto: AnswerCheckDTO): Observable<boolean> {
    return this.http.post<boolean>(`${this.apiUrl}/validate-answer`, answerDto);
  }

  startAndGetQuestions(quizId: number): Observable<QuizStartResponse> {
    return this.http.get<QuizStartResponse>(`${this.apiUrl}/${quizId}/play`);
  }

  // Validál és egyúttal ment is az adatbázisba az attemptId alapján
  validateAndSave(attemptId: number, dto: any): Observable<boolean> {
    return this.http.post<boolean>(`${this.apiUrl}/attempt/${attemptId}/validate`, dto);
  }

  // Opcionális: a kvíz végleges lezárása (időbélyeg mentése)
  finishAttempt(attemptId: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/attempt/${attemptId}/finish`, {});
  }
  getPopularQuizzes(): Observable<PopularQuizDTO[]> {
    return this.http.get<PopularQuizDTO[]>(`${this.apiUrl}/popular`);
  }
  
  getLeaderboard(quizId: number): Observable<QuizLeaderboard[]> {
    return this.http.get<QuizLeaderboard[]>(`${this.apiUrl}/${quizId}/leaderboard`);
  }
}