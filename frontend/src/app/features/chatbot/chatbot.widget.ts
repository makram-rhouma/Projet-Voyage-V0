import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

@Component({
  standalone: true,
  selector: 'app-chatbot-widget',
  imports: [CommonModule, FormsModule],
  styles: [`
    .widget { position: fixed; bottom: 16px; right: 16px; }
    .panel { width: 320px; height: 420px; }
  `],
  template: `
  <div class="widget">
    <button class="px-4 py-2 rounded-full shadow bg-blue-600 text-white" (click)="open = !open">IA</button>
    <div *ngIf="open" class="panel mt-2 p-2 rounded shadow bg-white dark:bg-neutral-800">
      <div class="h-72 overflow-auto text-sm space-y-2">
        <div *ngFor="let m of messages">
          <div [class]="m.role==='me' ? 'text-right' : ''">
            <span class="inline-block px-2 py-1 rounded bg-gray-200 dark:bg-neutral-700">{{m.text}}</span>
          </div>
        </div>
      </div>
      <form class="mt-2 flex gap-2" (ngSubmit)="send()">
        <input class="flex-1 border rounded px-2 py-1 bg-transparent" [(ngModel)]="input" name="input" placeholder="Conseils voyages d'affaires..." required />
        <button class="px-3 py-1 rounded bg-blue-600 text-white">Envoyer</button>
      </form>
    </div>
  </div>
  `
})
export class ChatbotWidget {
  open = false;
  input = '';
  messages: { role: 'me'|'bot', text: string }[] = [];
  constructor(private http: HttpClient) {}
  send() {
    const text = this.input.trim();
    if (!text) return;
    this.messages.push({ role: 'me', text });
    this.input = '';
    this.http.post<{answer:string}>('/api/ia/chat', { message: text, context: { role: 'user', language: 'fr' } })
      .subscribe({ next: r => this.messages.push({ role: 'bot', text: r.answer }), error: err => this.messages.push({ role: 'bot', text: "Le chatbot ne répond que sur le thème 'voyages d'affaires'." }) });
  }
}
