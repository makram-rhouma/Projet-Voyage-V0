import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { HttpClient } from '@angular/common/http';

@Component({
  standalone: true,
  selector: 'app-trip-detail',
  imports: [CommonModule],
  template: `
  <div *ngIf="trip" class="space-y-2">
    <div class="text-xl font-semibold">{{trip.destination}} ({{trip.startDate}} → {{trip.endDate}})</div>
    <div>Objet: {{trip.purpose}}</div>
    <div>Notes: {{trip.notes}}</div>
    <div class="mt-4">
      <h3 class="font-semibold mb-2">Matches</h3>
      <ul class="list-disc ml-4">
        <li *ngFor="let m of matches">Trip {{m.matchedTripId}} — score {{m.score}}</li>
      </ul>
    </div>
  </div>
  `
})
export class TripDetailView implements OnInit {
  trip: any; matches: any[] = [];
  constructor(private route: ActivatedRoute, private http: HttpClient) {}
  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.http.get(`/api/trips/${id}`).subscribe(t => this.trip = t);
    this.http.get<any[]>(`/api/trips/${id}/matches`).subscribe(m => this.matches = m);
  }
}
