import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { NgxChartsModule } from '@swimlane/ngx-charts';

@Component({
  standalone: true,
  selector: 'app-dashboard-view',
  imports: [CommonModule, NgxChartsModule],
  template: `
  <div class="grid gap-4 grid-cols-1 md:grid-cols-3">
    <div class="p-4 rounded-lg shadow bg-white dark:bg-neutral-800">Entreprises: {{overview?.nbEntreprises}}</div>
    <div class="p-4 rounded-lg shadow bg-white dark:bg-neutral-800">Taux invitations: {{(overview?.tauxInvitations*100)|number:'1.0-0'}}%</div>
  </div>
  <div class="mt-6 grid gap-4 md:grid-cols-2">
    <div class="p-4 rounded-lg shadow bg-white dark:bg-neutral-800">
      <h3 class="font-semibold mb-2">Voyages par destination</h3>
      <pre class="text-sm">{{overview?.voyagesParDestination | json}}</pre>
    </div>
  </div>
  `
})
export class DashboardView implements OnInit {
  overview: any;
  constructor(private http: HttpClient) {}
  ngOnInit(): void {
    this.http.get<any>('/api/dashboard/overview').subscribe(d => this.overview = d);
  }
}

