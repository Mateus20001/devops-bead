import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { UserService } from '../../services/user.service';
import { MatCard } from '@angular/material/card';
import { animate, style, transition, trigger } from '@angular/animations';
import { AnimationService } from '../../services/animation.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatInputModule,
    MatButtonModule,
    MatFormFieldModule,
    MatCard
  ],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  username: string = '';
  password: string = '';
  successMessage: string = '';
  errorMessage: string = '';

  constructor(private animationService: AnimationService, private userService: UserService, private router: Router) {}

  login() {
    const loginData = {
      username: this.username,
      password: this.password
    };
    this.userService.loginUser(loginData).subscribe({
      next: (response: any) => {
        // Save the JWT token from LoginResponse
        localStorage.setItem('token', response.token);
        localStorage.setItem('expiresIn', response.expiresIn);
        localStorage.setItem('roles', JSON.stringify(response.roles));
        this.successMessage = 'Login successful! Redirecting...';
        this.errorMessage = '';
        this.animationService.startLoginAnimation();
        // Navigate to home after a short delay
        setTimeout(() => {
          this.router.navigate(['/main']);
          this.userService.isLoggingIn = false; // Reset the login state
        }, 1200);
      },
      error: (error) => {
        // If backend sends ErrorResponse, 'error.error.message' gets the text
        this.errorMessage = error.error?.message || 'Invalid username or password.';
        this.successMessage = '';
      }
    });
  }
  goToRegister() {
    this.router.navigate(['/register']);
  }
}