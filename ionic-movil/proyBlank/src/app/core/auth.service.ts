import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';

export interface UsuarioActual {
  token: string;
  username: string;   // login
  user: string;       // nombre completo
  cedula: string;
  roles: string[];
}

/**
 * Pantalla de inicio del sistema (PDF punto 8.1): el usuario ingresa con "login" y "password" y la
 * app consume del backend la API "login" (POST /api/auth/login). La sesion se guarda en
 * localStorage con la clave 'currentUser' (igual que en la guia de laboratorio).
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private readonly clave = 'currentUser';

  private usuario = signal<UsuarioActual | null>(this.leer());
  currentUser = computed(() => this.usuario());
  isAuthenticated = computed(() => !!this.usuario());

  get token(): string | null {
    return this.usuario()?.token ?? null;
  }

  login(login: string, password: string): Observable<UsuarioActual> {
    return this.http.post<UsuarioActual>(`${environment.apiUrl}/auth/login`, { login, password }).pipe(
      tap((res) => {
        localStorage.setItem(this.clave, JSON.stringify(res));
        this.usuario.set(res);
      })
    );
  }

  logout(): void {
    localStorage.removeItem(this.clave);
    this.usuario.set(null);
    this.router.navigate(['/login']);
  }

  private leer(): UsuarioActual | null {
    try {
      const texto = localStorage.getItem(this.clave);
      return texto ? (JSON.parse(texto) as UsuarioActual) : null;
    } catch {
      return null;
    }
  }
}
