import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';

@Component({
  standalone: true,
  selector: 'app-forum-view',
  imports: [CommonModule, FormsModule, MatFormFieldModule, MatInputModule, MatButtonModule],
  template: `
  <div class="flex flex-col gap-6">
    <div class="p-4 rounded-lg shadow bg-white dark:bg-neutral-800">
      <h2 class="text-lg font-semibold mb-2">Nouveau post</h2>
      <form class="grid gap-2" (ngSubmit)="create()">
        <mat-form-field><mat-label>Titre</mat-label><input matInput [(ngModel)]="f.title" name="title" required></mat-form-field>
        <mat-form-field><mat-label>Contenu</mat-label><input matInput [(ngModel)]="f.content" name="content" required></mat-form-field>
        <button mat-raised-button color="primary">Publier</button>
      </form>
    </div>

    <div class="p-4 rounded-lg shadow bg-white dark:bg-neutral-800">
      <h2 class="text-lg font-semibold mb-2">Posts</h2>
      <div class="grid gap-2">
        <div *ngFor="let p of posts" class="p-3 border rounded">
          <div class="font-semibold">{{p.title}}</div>
          <div class="text-sm">{{p.content}}</div>
          <div class="mt-2 flex gap-2">
            <button mat-stroked-button (click)="react(p.id, 'LIKE')">Like</button>
            <button mat-stroked-button (click)="react(p.id, 'DISLIKE')">Dislike</button>
          </div>
        </div>
      </div>
    </div>
  </div>
  `
})
export class ForumView implements OnInit {
  f: any = { title: '', content: '' };
  posts: any[] = [];
  constructor(private http: HttpClient) {}
  ngOnInit(): void { this.reload(); }
  reload() { this.http.get<any[]>('/api/forum/posts').subscribe(p => this.posts = p); }
  create() { this.http.post('/api/forum/posts', this.f).subscribe(() => { this.f = {title:'', content:''}; this.reload(); }); }
  react(id: number, type: string) { this.http.post(`/api/forum/${id}/react`, { type }).subscribe(() => this.reload()); }
}
