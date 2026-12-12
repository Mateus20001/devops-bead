import { Routes } from '@angular/router';
import { RegisterComponent } from './components/register/register.component';
import { MainComponent } from './components/main/main.component';
import { LoginComponent } from './components/login/login.component';
import { ProfileComponent } from './components/profile/profile.component';
import { AddQuizComponent } from './components/add-quiz/add-quiz.component';
import { inject } from '@angular/core';
import { UserService } from './services/user.service';
import { QuizListComponent } from './components/quiz-list/quiz-list.component';
import { PlayQuizComponent } from './components/play-quiz/play-quiz.component';
export const routes: Routes = [{ path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'main', component: MainComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'profile', component: ProfileComponent },
  { path: 'add-quiz', component: AddQuizComponent, canActivate: [() => inject(UserService).isAdmin()] },
  { path: 'quizzes', component: QuizListComponent},
  { path: 'edit-quiz/:id', component: AddQuizComponent, canActivate: [() => inject(UserService).isAdmin()] },
  { path: 'play-quiz/:id', component: PlayQuizComponent },
  { path: 'home', redirectTo: 'main', pathMatch: 'full' },
  { path: '**', redirectTo: 'login' }];
