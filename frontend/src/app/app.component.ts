import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { NgIf, AsyncPipe } from '@angular/common';
import { AuthService } from './core/auth/auth.service';
import { ChatbotWidget } from './features/chatbot/chatbot.widget';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, MatToolbarModule, MatButtonModule, NgIf, AsyncPipe, ChatbotWidget],
  template: `
  <mat-toolbar color="primary" class="!sticky top-0 z-10">
    <span>Voyages & Affaires</span>
    <span class="flex-1"></span>
    <button mat-button *ngIf="!(auth.loggedIn$ | async)" routerLink="/auth/login">Login</button>
    <button mat-button *ngIf="auth.loggedIn$ | async" (click)="logout()">Logout</button>
  </mat-toolbar>
  <div class="p-4">
    <router-outlet></router-outlet>
    <app-chatbot-widget></app-chatbot-widget>
  </div>
  `
})
export class AppComponent {
  constructor(public auth: AuthService) {}
  logout() { this.auth.logout(); }
}
