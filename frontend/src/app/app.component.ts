import { CommonModule } from '@angular/common';
import { Component, OnInit, ChangeDetectionStrategy } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs/internal/operators/filter';
import { UserService } from './services/user.service';
import { AnimationService } from './services/animation.service';
import { MatButtonModule } from '@angular/material/button';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { animate, style, transition, trigger } from '@angular/animations';
import { timer } from 'rxjs/internal/observable/timer';
import { map } from 'rxjs/internal/operators/map';
import { Observable } from 'rxjs/internal/Observable';


@Component({
    selector: 'app-root',
    imports: [RouterOutlet, RouterLink,
        RouterLinkActive, CommonModule, MatToolbarModule, MatButtonModule, MatIconModule],
    templateUrl: './app.component.html',
    styleUrls: ['./app.component.scss'],
    changeDetection: ChangeDetectionStrategy.Eager,
    animations: [
        trigger('loginFade', [
            transition(':leave', [
                animate('500ms 200ms ease-in', style({ opacity: 0 }))
            ])
        ]),
        trigger('mainLayoutAnimation', [
            transition(':enter', [
                style({ opacity: 0 }),
                animate('400ms 700ms ease-out', style({ opacity: 1 }))
            ])
        ]),
        trigger('slideLeft', [
            transition(':leave', [
                animate('700ms ease-in', style({ transform: 'translateX(-100%)' }))
            ])
        ]),
        trigger('formFade', [
            transition(':leave', [
                animate('500ms ease-in', style({ opacity: 0, transform: 'translate(-50%, -50%) scale(0.9)' }))
            ])
        ])
    ]
})
export class AppComponent{
  title = 'QuizMode';
  private isRefreshing = false;
  private refreshThreshold = 30; // 30 másodperc
  timeLeft$: Observable<string> | undefined;
  isUserAdmin = false;
  isLoggingIn = false;
  isAuthPage: boolean = false;
  constructor(private router: Router, private animationService: AnimationService, private UserService: UserService) {
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd)
    ).subscribe((event: any) => {
      const url = event.urlAfterRedirects;
      this.isAuthPage = url.includes('/login') || url.includes('/register');
    });
    this.animationService.isLoggingIn$.subscribe(val => this.isLoggingIn = val);
    
    // Ha az oldal betöltődik (pl. logout után), alaphelyzetbe állítjuk
    this.router.events.subscribe(() => {
      if (this.router.url.includes('/login')) {
        this.animationService.reset();
      }
    });
  }
  ngOnInit() {
    this.isUserAdmin = this.isAdmin();
    this.initTimer();
  }
  logout() {
    this.UserService.logout();
    this.router.navigate(['/login']);
  }
  isAdmin(): boolean {
    return this.UserService.isAdmin();
  }
  initTimer() {
    this.timeLeft$ = timer(0, 1000).pipe(
      map(() => {
        const expirationStr = localStorage.getItem('expiresIn');
        if (!expirationStr) return '0:00';

        const expiresAt = +expirationStr; 
        const now = Date.now(); 
        
        const diffInSeconds = Math.floor((expiresAt - now) / 1000);

        // --- SILENT REFRESH LOGIKA ---
        // Ha még nem járt le, de átlépte a küszöböt (pl. 29 másodperc van hátra)
        if (diffInSeconds > 0 && diffInSeconds <= this.refreshThreshold) {
          // Fontos: a silentRefresh-ben érdemes egy flag-et használni, 
          // hogy ne indítson 30 kérést egymás után (másodpercenként egyet)
          this.silentRefresh();
        }

        if (diffInSeconds <= 0) {
          if (!this.isAuthPage) {
            console.warn('A munkamenet lejárt, kijelentkezés...');
            this.logout(); 
          }
          return 'Lejárt';
        }

        const min = Math.floor(diffInSeconds / 60);
        const sec = diffInSeconds % 60;
        return `${min}:${sec.toString().padStart(2, '0')}`;
      })
    );
  }

  silentRefresh() {
    if (this.isRefreshing) return; // Ha már folyamatban van, ne indíts újat

    this.isRefreshing = true;
    this.UserService.refreshToken().subscribe({
      next: () => {
        console.log('Token sikeresen frissítve!');
        this.isRefreshing = false; // Sikeres frissítés után újra engedélyezzük
      },
      error: () => {
        this.isRefreshing = false;
        this.logout();
      }
    });
  }
}