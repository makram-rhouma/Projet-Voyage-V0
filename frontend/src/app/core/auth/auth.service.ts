import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, tap } from 'rxjs';

interface Tokens { accessToken: string; refreshToken: string; }

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly baseUrl = '/api';
  private readonly tokenKey = 'va_tokens';
  readonly loggedIn$ = new BehaviorSubject<boolean>(this.hasTokens());

  constructor(private http: HttpClient) {}

  login(identifier: string, password: string) {
    return this.http.post<Tokens>(`${this.baseUrl}/auth/login`, { identifier, password }).pipe(
      tap(t => this.setTokens(t))
    );
  }

  registerCompany(payload: any) {
    return this.http.post(`${this.baseUrl}/auth/register-company`, payload);
  }

  acceptInvite(payload: any) {
    return this.http.post(`${this.baseUrl}/auth/accept-invite`, payload);
  }

  me() {
    return this.http.get(`${this.baseUrl}/users/me`);
  }

  get accessToken(): string | null { return this.tokens?.accessToken ?? null; }
  get refreshToken(): string | null { return this.tokens?.refreshToken ?? null; }

  logout() { localStorage.removeItem(this.tokenKey); this.loggedIn$.next(false); }

  private setTokens(t: Tokens) { localStorage.setItem(this.tokenKey, JSON.stringify(t)); this.loggedIn$.next(true); }
  private get tokens(): Tokens | null { const raw = localStorage.getItem(this.tokenKey); return raw ? JSON.parse(raw) : null; }
  private hasTokens(): boolean { return !!this.tokens?.accessToken; }
}
