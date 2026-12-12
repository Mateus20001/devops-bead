import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { UserService } from '../../services/user.service';
import { MatCard } from '@angular/material/card';
import { Router } from '@angular/router';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatInputModule,
    MatButtonModule,
    MatFormFieldModule,
    MatCard
  ],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.scss']
})
export class RegisterComponent {
  firstName: string = '';
  lastName: string = '';
  username: string = '';
  password: string = '';

  successMessage: string = '';
  errorMessage: string = '';

  constructor(private userService: UserService, private router: Router) {}

  register() {
    const user = { 
      firstName: this.firstName, 
      lastName: this.lastName, 
      username: this.username, 
      password: this.password 
    };

    this.userService.createUser(user).subscribe({
      next: (response) => {
        this.successMessage = 'Registration successful!';
        this.errorMessage = '';
        this.resetForm();
      },
      error: (error) => {
        // If your backend returns the "Username taken" message, display it here
        this.errorMessage = error.error || 'Registration failed. Please try again.';
        this.successMessage = '';
      }
    });
  }

  private resetForm() {
    this.firstName = '';
    this.lastName = '';
    this.username = '';
    this.password = '';
  }

  goToLogin() {
    this.router.navigate(['/login']);
  }
}