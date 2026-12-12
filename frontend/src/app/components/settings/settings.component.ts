import { Component, ChangeDetectionStrategy } from '@angular/core';

import { MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { FormsModule } from '@angular/forms';

@Component({
    selector: 'app-settings',
    imports: [MatDialogModule, MatSlideToggleModule, MatButtonModule, MatIconModule, FormsModule],
    templateUrl: './settings.component.html',
    changeDetection: ChangeDetectionStrategy.Eager,
    styleUrl: './settings.component.scss'
})
export class SettingsDialogComponent {
  soundsEnabled: boolean = localStorage.getItem('soundsEnabled') !== 'false';

  constructor(private dialogRef: MatDialogRef<SettingsDialogComponent>) {}

  toggleSounds(enabled: boolean) {
    localStorage.setItem('soundsEnabled', String(enabled));
  }

  close() {
    this.dialogRef.close();
  }
}
