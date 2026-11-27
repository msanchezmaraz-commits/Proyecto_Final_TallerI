import { Component, inject } from '@angular/core';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-inicio',
  standalone: true,
  template: `
    <div class="card shadow-sm" style="max-width: 36rem;">
      <div class="card-body">
        <h2 class="h4 mb-2">Gestión de Bibliotecas</h2>
        @if (authService.isAuthenticated()) {
          <p class="mb-1">Bienvenido, <strong>{{ authService.currentUser()?.user }}</strong>.</p>
          <p class="text-secondary mb-0">
            Elige una opción del menú de la izquierda. Cada rol seleccionado arriba
            muestra sus propios menús.
          </p>
        } @else {
          <p class="text-secondary mb-0">
            Haz clic en el ícono de usuario (arriba a la derecha) y luego en
            <strong>Conectarse</strong> para ingresar al sistema.
          </p>
        }
      </div>
    </div>
  `
})
export class Inicio {
  authService = inject(AuthService);
}
