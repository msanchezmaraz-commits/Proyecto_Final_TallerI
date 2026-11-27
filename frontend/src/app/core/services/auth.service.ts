import { Injectable, signal, computed } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, tap, catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthResponse, LoginRequest } from '../models/api-response.model';

const TOKEN_KEY = 'biblioteca_token';
const USER_KEY = 'biblioteca_user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private currentUserSignal = signal<AuthResponse | null>(this.loadUserFromStorage());

  currentUser = computed(() => this.currentUserSignal());
  isAuthenticated = computed(() => !!this.currentUserSignal());

  constructor(private http: HttpClient) {}

  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiUrl}/auth/login`, data).pipe(
      tap((res) => {
        localStorage.setItem(TOKEN_KEY, res.token);
        localStorage.setItem(USER_KEY, JSON.stringify(res));
        this.currentUserSignal.set(res);
        this.logIngresoExitoso(res);
      }),
      catchError((error: HttpErrorResponse) => {
        this.logIngresoFallido(error);
        return throwError(() => error);
      })
    );
  }

  private logIngresoExitoso(res: AuthResponse): void {
    const fechaLiteral = new Date(res.fecha + 'T00:00:00').toLocaleDateString('es-BO', {
      day: 'numeric',
      month: 'long',
      year: 'numeric',
    });

    console.group('%c✔ Ingreso al sistema exitoso', 'color:#16a34a; font-weight:bold; font-size:13px;');
    console.log('Fecha/hora de ingreso:', new Date().toLocaleString());
    console.log('Fecha :', fechaLiteral);
    console.log('Usuario (username):', res.username);
    console.log('Nombre completo (user):', res.user);
    console.log('Cedula:', res.cedula);
    console.log('Código de la foto (codper):', res.codper);
    console.log('Archivo de la foto (en el backend):', res.foto ?? '(sin foto: se usa la foto por defecto)');
    console.log('Roles:', res.roles);
    console.log('Token JWT:', res.token);
    console.groupEnd();
  }

  private logCierreSesion(res: AuthResponse): void {
    console.group('%c⏻ Cierre de sesión', 'color:#ea580c; font-weight:bold; font-size:13px;');
    console.log('Fecha/hora de cierre de sesión:', new Date().toLocaleString());
    console.log('Usuario (username):', res.username);
    console.log('Código de la foto (codper):', res.codper);
    console.groupEnd();
  }

  private logIngresoFallido(error: HttpErrorResponse): void {
    console.group('%c✘ Excepción al iniciar sesión', 'color:#dc2626; font-weight:bold; font-size:13px;');
    console.log('Fecha/hora del intento:', new Date().toLocaleString());
    console.log('Status HTTP:', error.status, error.statusText);
    console.log('Mensaje del backend:', error.error?.mensaje ?? error.message);
    console.error('Excepción completa:', error);
    console.groupEnd();
  }

  logout(): void {
    const usuario = this.currentUserSignal();
    if (usuario) {
      this.logCierreSesion(usuario);
    }
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    this.currentUserSignal.set(null);
  }

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  private loadUserFromStorage(): AuthResponse | null {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  }
}
