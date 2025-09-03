import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  standalone: true,
  selector: 'app-login',
  imports: [CommonModule, FormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
  <div class="max-w-md mx-auto mt-10 p-6 bg-white dark:bg-neutral-800 rounded-lg shadow">
    <h2 class="text-xl font-semibold mb-4">Connexion</h2>
    <form (ngSubmit)="submit()">
      <mat-form-field class="w-full"><mat-label>Email ou nom d'utilisateur</mat-label>
        <input matInput [(ngModel)]="identifier" name="identifier" required />
      </mat-form-field>
      <mat-form-field class="w-full"><mat-label>Mot de passe</mat-label>
        <input matInput type="password" [(ngModel)]="password" name="password" required />
      </mat-form-field>
      <button mat-raised-button color="primary" class="w-full">Se connecter</button>
    </form>
    <div class="mt-4 text-sm">
      <a class="text-blue-600" routerLink="/auth/register-company">Créer la première entreprise</a>
    </div>
  </div>
  `
})
export class LoginComponent {
  identifier = '';
  password = '';
  constructor(private auth: AuthService, private router: Router) {}
  submit() {
    this.auth.login(this.identifier, this.password).subscribe({ next: () => this.router.navigateByUrl('/dashboard') });
  }
}
