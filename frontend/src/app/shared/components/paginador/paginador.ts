import { Component, computed, input, output } from '@angular/core';

/**
 * Paginador de las pantallas de gestion: "<< 1 2 3 4 5 >>".
 * La pagina es 0-based (igual que el backend). Muestra como maximo 5 numeros alrededor de la actual.
 */
@Component({
  selector: 'app-paginador',
  standalone: true,
  template: `
    @if (totalPaginas() > 1) {
      <nav class="d-flex justify-content-between align-items-center flex-wrap gap-2">
        <span class="text-secondary small">{{ totalElementos() }} registro(s)</span>
        <ul class="pagination pagination-sm mb-0">
          <li class="page-item" [class.disabled]="pagina() === 0">
            <button type="button" class="page-link" (click)="ir(pagina() - 1)">&laquo;</button>
          </li>
          @for (p of paginasVisibles(); track p) {
            <li class="page-item" [class.active]="p === pagina()">
              <button type="button" class="page-link" (click)="ir(p)">{{ p + 1 }}</button>
            </li>
          }
          <li class="page-item" [class.disabled]="pagina() >= totalPaginas() - 1">
            <button type="button" class="page-link" (click)="ir(pagina() + 1)">&raquo;</button>
          </li>
        </ul>
      </nav>
    } @else {
      <span class="text-secondary small">{{ totalElementos() }} registro(s)</span>
    }
  `
})
export class Paginador {
  pagina = input.required<number>();
  totalPaginas = input.required<number>();
  totalElementos = input.required<number>();
  cambiar = output<number>();

  paginasVisibles = computed(() => {
    const total = this.totalPaginas();
    const actual = this.pagina();
    const inicio = Math.max(0, Math.min(actual - 2, total - 5));
    const fin = Math.min(total, inicio + 5);
    return Array.from({ length: fin - inicio }, (_, i) => inicio + i);
  });

  ir(p: number): void {
    if (p < 0 || p >= this.totalPaginas() || p === this.pagina()) return;
    this.cambiar.emit(p);
  }
}
