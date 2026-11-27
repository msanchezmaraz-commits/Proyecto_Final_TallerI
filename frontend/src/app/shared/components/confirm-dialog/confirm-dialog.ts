import { Component, input, output } from '@angular/core';

/**
 * B-5. VENTANA DE DIALOGO: pantalla de dialogo general para confirmar las transacciones
 * (guardar, modificar, eliminar, habilitar). Se usa asi:
 *   <app-confirm-dialog [mensaje]="'¿Seguro de eliminar?'" (aceptar)="..." (cancelar)="..." />
 */
@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  template: `
    <div class="modal fade show d-block fondo-confirmacion" tabindex="-1">
      <div class="modal-dialog modal-dialog-centered modal-sm">
        <div class="modal-content text-center">
          <div class="modal-body py-4">
            <p class="mb-4">{{ mensaje() }}</p>
            <div class="d-flex justify-content-center gap-2">
              <button type="button" class="btn btn-primary px-4" (click)="aceptar.emit()">Aceptar</button>
              <button type="button" class="btn btn-secondary px-4" (click)="cancelar.emit()">Cancelar</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [
    `
      /* Siempre queda encima de cualquier otro modal (formularios, detalle) */
      .fondo-confirmacion {
        background: rgba(0, 0, 0, 0.5);
        z-index: 1060;
        overflow-y: auto;
      }
    `
  ]
})
export class ConfirmDialog {
  mensaje = input.required<string>();
  aceptar = output<void>();
  cancelar = output<void>();
}
