import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class AudioService {

  private playSound(fileName: string) {
    const soundsEnabled = localStorage.getItem('soundsEnabled') !== 'false';
  
    if (!soundsEnabled) return;
    const audio = new Audio();
    console.log(`Playing sound: ${fileName}`);
    audio.src = fileName;
    audio.load();
    audio.play().catch(err => console.log('Audio play blocked by browser:', err));
  }
  playCorrect() {
    this.playSound('quiz-good.mp3');
  }

  playStart() {
    this.playSound('quiz-good.mp3');
  }

  playWrong() {
    this.playSound('quiz-bad.mp3');
  }

  playResult(percentage: number) {
    if (percentage >= 80) {
      this.playSound('congratulations.mp3');
    } else if (percentage < 50) {
      this.playSound('sad-trumphet.mp3');
    }
  }
}