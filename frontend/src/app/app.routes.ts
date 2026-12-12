import { Routes } from '@angular/router';
import { inject } from '@angular/core';
import { UserService } from './services/user.service';
export const routes: Routes = [{ path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'main', loadComponent: () => import('./components/main/main.component').then(m => m.MainComponent) },
  { path: 'login', loadComponent: () => import('./components/login/login.component').then(m => m.LoginComponent) },
  { path: 'register', loadComponent: () => import('./components/register/register.component').then(m => m.RegisterComponent) },
  { path: 'profile', loadComponent: () => import('./components/profile/profile.component').then(m => m.ProfileComponent) },
  { path: 'add-quiz', loadComponent: () => import('./components/add-quiz/add-quiz.component').then(m => m.AddQuizComponent), canActivate: [() => inject(UserService).isAdmin()] },
  { path: 'quizzes', loadComponent: () => import('./components/quiz-list/quiz-list.component').then(m => m.QuizListComponent) },
  { path: 'edit-quiz/:id', loadComponent: () => import('./components/add-quiz/add-quiz.component').then(m => m.AddQuizComponent), canActivate: [() => inject(UserService).isAdmin()] },
  { path: 'play-quiz/:id', loadComponent: () => import('./components/play-quiz/play-quiz.component').then(m => m.PlayQuizComponent) },
  { path: 'home', redirectTo: 'main', pathMatch: 'full' },
  { path: '**', redirectTo: 'login' }];
