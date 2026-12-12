
import { Component, Inject, ChangeDetectionStrategy } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormField, MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';

@Component({
    selector: 'app-username-dialog',
    imports: [MatDialogModule, FormsModule, MatFormFieldModule, MatButtonModule, MatInputModule],
    templateUrl: './username-dialog.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrl: './username-dialog.component.scss'
})
export class UsernameDialogComponent {
  newUsername: string = '';

  constructor(
    public dialogRef: MatDialogRef<UsernameDialogComponent>,
    @Inject(MAT_DIALOG_DATA) public data: { currentUsername: string }
  ) {
    this.newUsername = data.currentUsername;
  }

  onNoClick(): void {
    this.dialogRef.close();
  }
}
