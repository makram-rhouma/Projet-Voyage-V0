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
  selector: 'app-register-company',
  imports: [CommonModule, FormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
  <div class="max-w-xl mx-auto mt-10 p-6 bg-white dark:bg-neutral-800 rounded-lg shadow">
    <h2 class="text-xl font-semibold mb-4">Créer la première entreprise</h2>
    <form (ngSubmit)="submit()">
      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <mat-form-field><mat-label>Entreprise</mat-label>
          <input matInput [(ngModel)]="form.companyName" name="companyName" required />
        </mat-form-field>
        <mat-form-field><mat-label>Domaine d'activité</mat-label>
          <input matInput [(ngModel)]="form.domainActivity" name="domainActivity" />
        </mat-form-field>
        <mat-form-field><mat-label>Pays</mat-label>
          <input matInput [(ngModel)]="form.country" name="country" />
        </mat-form-field>
        <mat-form-field><mat-label>Username (Admin)</mat-label>
          <input matInput [(ngModel)]="form.username" name="username" required />
        </mat-form-field>
        <mat-form-field><mat-label>Email (Admin)</mat-label>
          <input matInput type="email" [(ngModel)]="form.email" name="email" required />
        </mat-form-field>
        <mat-form-field><mat-label>Mot de passe</mat-label>
          <input matInput type="password" [(ngModel)]="form.password" name="password" required />
        </mat-form-field>
      </div>
      <button mat-raised-button color="primary" class="w-full mt-4">Créer</button>
    </form>
  </div>
  `
})
export class RegisterCompanyComponent {
  form: any = { companyName: '', domainActivity: '', country: '', username: '', email: '', password: '' };
  constructor(private auth: AuthService, private router: Router) {}
  submit() {
    this.auth.registerCompany(this.form).subscribe({ next: () => this.router.navigateByUrl('/dashboard') });
  }
}
