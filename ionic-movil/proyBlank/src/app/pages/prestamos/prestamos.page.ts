import { Component, OnInit, inject, signal } from '@angular/core';
import { AuthService } from '../../core/auth.service';
import { Prestamo, PrestamoService } from '../../core/prestamo.service';
import {
  IonBadge, IonButton, IonButtons, IonContent, IonHeader, IonItem, IonLabel, IonList,
  IonNote, IonRefresher, IonRefresherContent, IonSpinner, IonTitle, IonToolbar
} from '../../ionic-imports';

/**
 * Lista de prestamos del usuario (PDF punto 8.1): cada prestamo muestra sus datos y, al hacer click
 * en el prestamo, se despliega el detalle (libros).
 */
@Component({
  selector: 'app-prestamos',
  standalone: true,
  imports: [
    IonHeader, IonToolbar, IonTitle, IonButtons, IonButton, IonContent, IonList, IonItem,
    IonLabel, IonNote, IonBadge, IonSpinner, IonRefresher, IonRefresherContent
  ],
  template: `
    <ion-header>
      <ion-toolbar color="primary">
        <ion-title>Lista Préstamos</ion-title>
        <ion-buttons slot="end">
          <ion-button (click)="salir()">Salir</ion-button>
        </ion-buttons>
      </ion-toolbar>
    </ion-header>

    <ion-content>
      <ion-refresher slot="fixed" (ionRefresh)="refrescar($event)">
        <ion-refresher-content></ion-refresher-content>
      </ion-refresher>

      <p class="ion-padding-horizontal ion-padding-top" style="margin: 0">
        Hola, <strong>{{ auth.currentUser()?.user }}</strong>
      </p>

      @if (cargando()) {
        <div class="ion-text-center ion-padding"><ion-spinner></ion-spinner></div>
      } @else if (error()) {
        <p class="ion-padding" style="color: var(--ion-color-danger)">{{ error() }}</p>
      } @else if (prestamos().length === 0) {
        <p class="ion-padding">No tienes préstamos registrados.</p>
      } @else {
        <ion-list>
          @for (p of prestamos(); track p.codp) {
            <ion-item button detail="false" (click)="alternar(p.codp)">
              <ion-label>
                <h2 style="color: #b3261e">- Préstamo {{ p.codp }} - {{ p.tipo }}</h2>
                <p>Fecha: {{ p.fecha }} · Desde {{ p.fini }} hasta {{ p.ffin }}</p>
              </ion-label>
              <ion-badge slot="end" [color]="p.estado === 'Prestado' ? 'warning' : 'success'">{{ p.estado }}</ion-badge>
            </ion-item>

            @if (abierto() === p.codp) {
              @for (l of p.libros; track l.codinv) {
                <ion-item lines="none" style="--padding-start: 40px">
                  <ion-label>- {{ l.titulo }}</ion-label>
                  <ion-note slot="end" [color]="l.devuelto ? 'success' : 'warning'">
                    {{ l.devuelto ? 'Devuelto' : 'Prestado' }} · Inv. {{ l.codinv }}
                  </ion-note>
                </ion-item>
              }
            }
          }
        </ion-list>
      }
    </ion-content>
  `
})
export class PrestamosPage implements OnInit {
  auth = inject(AuthService);
  private service = inject(PrestamoService);

  prestamos = signal<Prestamo[]>([]);
  abierto = signal<number | null>(null);
  cargando = signal(true);
  error = signal<string | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  cargar(alTerminar?: () => void): void {
    this.service.misPrestamos().subscribe({
      next: (lista) => {
        this.prestamos.set(lista);
        this.error.set(null);
        this.cargando.set(false);
        alTerminar?.();
      },
      error: (e) => {
        this.cargando.set(false);
        this.error.set(e.status === 401 || e.status === 403
          ? 'Tu sesión expiró. Sal y vuelve a ingresar.'
          : 'No se pudieron cargar los préstamos.');
        alTerminar?.();
      }
    });
  }

  refrescar(evento: any): void {
    this.cargar(() => evento.target.complete());
  }

  // Click en el prestamo: despliega (o cierra) el detalle de libros
  alternar(codp: number): void {
    this.abierto.set(this.abierto() === codp ? null : codp);
  }

  salir(): void {
    this.auth.logout();
  }
}
