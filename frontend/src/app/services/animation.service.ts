import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AnimationService {

  private isLoggingInSource = new BehaviorSubject<boolean>(false);
  isLoggingIn$ = this.isLoggingInSource.asObservable();

  startLoginAnimation() {
    this.isLoggingInSource.next(true);
  }

  reset() {
    this.isLoggingInSource.next(false);
  }
}
