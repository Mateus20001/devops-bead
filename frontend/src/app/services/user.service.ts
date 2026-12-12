import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, tap } from 'rxjs';

export interface LoginUser {
  username: string;
  password: string;
}
export interface UserListing {
  username: string;
  password: string;
}
export interface UserRegister {
  username: string;
  password: string;
  firstName: string;
  lastName: string;
}
export interface UserDetailsDTO {
  firstName: string;
  lastName: string;
  username: string;
  roles: string[];
  createdAt: Date;
  updatedAt: Date;
}
export interface UserQuizHistory {
  title: string;
  score: number;
  totalQuestions: number;
  completedAt: string;
  answers: {
    questionText: string;
    userAnswer: string;
    correctAnswer: string;
    isCorrect: boolean;
  }[];
}

@Injectable({
  providedIn: 'root'
})
export class UserService {
  public isLoggingIn: boolean = false;
  private apiUrl = 'http://localhost:8080/api/users';

  constructor(private http: HttpClient) {}

  getUsers(): Observable<UserListing[]> {
    return this.http.get<UserListing[]>(this.apiUrl);
  }

  createUser(user: UserRegister): Observable<UserRegister> {
    return this.http.post<UserRegister>(`${this.apiUrl}/register`, user);
  }

  loginUser(user: LoginUser): Observable<LoginUser> {
    return this.http.post<LoginUser>(`${this.apiUrl}/login`, user);
  }
  saveToken(token: string): void {
    localStorage.setItem('token', token);
  }

  // Kiolvassuk a tokent
  getToken(): string | null {
    return localStorage.getItem('token');
  }

  // Kijelentkezés / Törlés
  logout(): void {
    localStorage.removeItem('token');
  }

  // Ellenőrizzük, hogy be van-e jelentkezve
  isLoggedIn(): boolean {
    const token = this.getToken();
    if (!token) return false;
    
    // Opcionális: Megnézzük a token lejáratát (Base64 decode a payloadból)
    const payload = JSON.parse(atob(token.split('.')[1]));
    const expiry = payload.exp * 1000; // másodperc -> miliszekundum
    
    if (Date.now() > expiry) {
      this.logout(); // Ha lejárt, töröljük
      return false;
    }
    return true;
  }
  isAdmin(): boolean {
    const rolesJson = localStorage.getItem('roles');
    
    if (!rolesJson) {
      return false;
    }

    try {
      const roles: string[] = JSON.parse(rolesJson);
      // Ellenőrizzük, hogy a tömb tartalmazza-e az admin szerepkört
      return roles.includes('ROLE_ADMIN');
    } catch (e) {
      console.error("Hiba a szerepkörök beolvasásakor", e);
      return false;
    }
  }

  refreshToken() {
    const token = localStorage.getItem('token');
    return this.http.post<any>(`${this.apiUrl}/auth/refresh`, { token }).pipe(
      tap(res => {
        localStorage.setItem('token', res.token);
        localStorage.setItem('expiresIn', res.expiresIn); // Az új lejárati idő
        localStorage.setItem('roles', JSON.stringify(res.roles));
      })
    );
  }
  getUserDetails(): Observable<UserDetailsDTO> {
    return this.http.get<UserDetailsDTO>(`${this.apiUrl}/me/details`);
  }
  // Username váltás
  changeUsername(newUsername: string): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/me/change-username`, { newUsername });
  }

  // Jelszó váltás
  changePassword(passwordData: any): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/me/change-password`, passwordData);
  }

  
  getMyQuizHistory(): Observable<UserQuizHistory[]> {
    return this.http.get<UserQuizHistory[]>(`${this.apiUrl}/me/history`);
  }
}