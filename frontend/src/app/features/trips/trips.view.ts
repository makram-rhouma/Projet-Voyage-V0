import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common'; import { RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';

@Component({
  standalone: true,
  selector: 'app-trips-view',
  imports: [CommonModule, RouterLink, FormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
  <div class="flex flex-col gap-6">
    <div class="p-4 rounded-lg shadow bg-white dark:bg-neutral-800">
      <h2 class="text-lg font-semibold mb-2">Créer un voyage</h2>
      <form class="grid md:grid-cols-5 gap-2" (ngSubmit)="create()">
        <mat-form-field><mat-label>Destination</mat-label><input matInput [(ngModel)]="f.destination" name="destination" required></mat-form-field>
        <mat-form-field><mat-label>Début</mat-label><input matInput type="date" [(ngModel)]="f.startDate" name="startDate" required></mat-form-field>
        <mat-form-field><mat-label>Fin</mat-label><input matInput type="date" [(ngModel)]="f.endDate" name="endDate" required></mat-form-field>
        <mat-form-field><mat-label>Objet</mat-label><input matInput [(ngModel)]="f.purpose" name="purpose" placeholder="SEMINAIRE|VISITE|REUNION|AUTRE" required></mat-form-field>
        <button mat-raised-button color="primary">Ajouter</button>
      </form>
    </div>

    <div class="p-4 rounded-lg shadow bg-white dark:bg-neutral-800">
      <h2 class="text-lg font-semibold mb-2">Mes voyages</h2>
      <div class="grid gap-2">
        <div *ngFor="let t of trips" class="p-3 border rounded">
          <div class="font-semibold">{{t.destination}} ({{t.startDate}} → {{t.endDate}})</div>
          <div class="text-sm">{{t.purpose}}</div>
          <a class="text-blue-600 text-sm" [routerLink]="['/trips', t.id]">Voir détails</a>
        </div>
      </div>
    </div>
  </div>
  `
})
export class TripsView implements OnInit {
  trips: any[] = [];
  f: any = { destination: '', startDate: '', endDate: '', purpose: 'SEMINAIRE', notes: '' };
  constructor(private http: HttpClient) {}
  ngOnInit(): void { this.reload(); }
  reload() { this.http.get<any[]>('/api/trips').subscribe(t => this.trips = t); }
  create() { this.http.post('/api/trips', this.f).subscribe(() => this.reload()); }
}
