import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../core/auth.service';
import {
  IonButton, IonContent, IonHeader, IonInput, IonSpinner, IonTitle, IonToolbar
} from '../../ionic-imports';

/** 8.1 Pantalla de inicio del sistema: "INICIAR SESION CON" login y password. */
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [IonHeader, IonToolbar, IonTitle, IonContent, IonInput, IonButton, IonSpinner],
  template: `
    <ion-header>
      <ion-toolbar color="primary">
        <ion-title>Biblioteca UAJMS</ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <div style="max-width: 420px; margin: 24px auto 0">
        <h2 style="color: #3b4cca; font-style: italic; font-weight: 700">INICIAR SESION CON:</h2>

        <ion-input
          label="Login:"
          labelPlacement="stacked"
          fill="outline"
          placeholder="Ingrese login."
          autocapitalize="off"
          [value]="login()"
          (ionInput)="login.set($any($event).detail.value ?? '')"
        ></ion-input>

        <ion-input
          style="margin-top: 16px"
          label="Password:"
          labelPlacement="stacked"
          fill="outline"
          type="password"
          placeholder="Ingrese su password."
          [value]="password()"
          (ionInput)="password.set($any($event).detail.value ?? '')"
          (keyup.enter)="entrar()"
        ></ion-input>

        @if (error()) {
          <p style="color: var(--ion-color-danger); margin-top: 12px">{{ error() }}</p>
        }

        <ion-button expand="block" style="margin-top: 20px" [disabled]="cargando()" (click)="entrar()">
          <span>{{ cargando() ? 'Ingresando...' : 'Ingresar' }}</span>
        </ion-button>
      </div>
    </ion-content>
  `
})
export class LoginPage {
  private auth = inject(AuthService);
  private router = inject(Router);

  login = signal('');
  password = signal('');
  cargando = signal(false);
  error = signal<string | null>(null);

  entrar(): void {
    if (!this.login().trim() || !this.password()) {
      this.error.set('Ingrese su login y su password.');
      return;
    }
    this.cargando.set(true);
    this.error.set(null);
    this.auth.login(this.login().trim(), this.password()).subscribe({
      next: () => {
        this.cargando.set(false);
        this.router.navigate(['/prestamos']);
      },
      error: (e: HttpErrorResponse) => {
        this.cargando.set(false);
        this.error.set(
          e.status === 0
            ? 'No se pudo conectar con el backend. Revise la URL en environment.ts.'
            : e.error?.mensaje ?? 'Login o password incorrectos.'
        );
      }
    });
  }
}
