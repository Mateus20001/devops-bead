
import { Component, ChangeDetectionStrategy } from '@angular/core';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';

@Component({
    selector: 'app-password-dialog',
    imports: [MatDialogModule, FormsModule, MatFormFieldModule, MatIconModule, ReactiveFormsModule, MatInputModule, MatButtonModule],
    templateUrl: './password-dialog.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrl: './password-dialog.component.scss'
})
export class PasswordDialogComponent {
  pwForm: FormGroup;
  hide = true;

  constructor(
    private fb: FormBuilder,
    public dialogRef: MatDialogRef<PasswordDialogComponent>
  ) {
    this.pwForm = this.fb.group({
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', [Validators.required]]
    }, { validators: this.checkPasswords });
  }

  checkPasswords(group: FormGroup) {
    const pass = group.get('newPassword')?.value;
    const confirmPass = group.get('confirmPassword')?.value;
    return pass === confirmPass ? null : { notSame: true };
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

  submit() {
    if (this.pwForm.valid) {
      this.dialogRef.close(this.pwForm.value);
    }
  }
}
