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
  selector: 'app-accept-invite',
  imports: [CommonModule, FormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
  <div class="max-w-md mx-auto mt-10 p-6 bg-white dark:bg-neutral-800 rounded-lg shadow">
    <h2 class="text-xl font-semibold mb-4">Accepter une invitation</h2>
    <form (ngSubmit)="submit()">
      <mat-form-field class="w-full"><mat-label>Token</mat-label>
        <input matInput [(ngModel)]="form.token" name="token" required />
      </mat-form-field>
      <mat-form-field class="w-full"><mat-label>Username</mat-label>
        <input matInput [(ngModel)]="form.username" name="username" required />
      </mat-form-field>
      <mat-form-field class="w-full"><mat-label>Mot de passe</mat-label>
        <input matInput type="password" [(ngModel)]="form.password" name="password" required />
      </mat-form-field>
      <button mat-raised-button color="primary" class="w-full">Créer mon compte</button>
    </form>
  </div>
  `
})
export class AcceptInviteComponent {
  form: any = { token: '', username: '', password: '' };
  constructor(private auth: AuthService, private router: Router) {}
  submit() { this.auth.acceptInvite(this.form).subscribe({ next: () => this.router.navigateByUrl('/dashboard') }); }
}
