import { Component, OnInit, inject, signal } from '@angular/core';
import { DevolucionService } from './devolucion.service';
import { DetalleDevolucion, Devolucion } from './devolucion.model';
import { ConfirmDialog } from '../../shared/components/confirm-dialog/confirm-dialog';
import { Paginador } from '../../shared/components/paginador/paginador';
import { mensajeErrorHttp } from '../../core/utils/http-error';
import { mostrarFecha } from '../../core/utils/fechas';

/**
 * Pantalla B-14 Anulacion de Devoluciones (PDF pag. 48): lista las devoluciones registradas con filtros
 * de fecha inicio / fecha fin / estudiante y radios Activos/Bajas/Todos. El icono B elimina la devolucion
 * y revierte los ejemplares a "prestados" (con confirmacion B-5).
 */
@Component({
  selector: 'app-anulacion-crud',
  standalone: true,
  imports: [ConfirmDialog, Paginador],
  templateUrl: './anulacion-crud.html',
  styleUrl: './anulacion-crud.css'
})
export class AnulacionCrud implements OnInit {
  private service = inject(DevolucionService);

  readonly mostrarFecha = mostrarFecha;

  error = signal<string | null>(null);
  mensaje = signal<string | null>(null);

  items = signal<Devolucion[]>([]);
  cargando = signal(true);
  fechaIni = signal('');
  fechaFin = signal('');
  estudianteFiltro = signal('');
  estadoFiltro = signal<'' | '1' | '0'>('1');
  pagina = signal(0);
  totalPaginas = signal(1);
  totalElementos = signal(0);

  seleccionado = signal<Devolucion | null>(null);
  detalle = signal<DetalleDevolucion[]>([]);

  confirmacion = signal<{ mensaje: string; ejecutar: () => void } | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    const filtros = { fechaIni: this.fechaIni(), fechaFin: this.fechaFin(), estudiante: this.estudianteFiltro() };
    this.service.listar(filtros, this.estadoFiltro(), this.pagina(), 15).subscribe({
      next: (data) => {
        if (data.content.length === 0 && this.pagina() > 0) {
          this.pagina.set(this.pagina() - 1);
          this.cargar();
          return;
        }
        this.items.set(data.content);
        this.totalPaginas.set(Math.max(data.totalPages, 1));
        this.totalElementos.set(data.totalElements);
        this.cargando.set(false);
        const s = this.seleccionado();
        if (s && !data.content.some((d) => d.codd === s.codd)) {
          this.seleccionado.set(null);
          this.detalle.set([]);
        }
      },
      error: (e) => {
        this.cargando.set(false);
        this.error.set(mensajeErrorHttp(e));
      }
    });
  }

  recargar(): void {
    this.pagina.set(0);
    this.cargar();
  }

  onCambioEstado(v: '' | '1' | '0'): void {
    this.estadoFiltro.set(v);
    this.recargar();
  }

  irAPagina(p: number): void {
    if (p < 0 || p >= this.totalPaginas()) return;
    this.pagina.set(p);
    this.cargar();
  }

  seleccionar(d: Devolucion): void {
    this.seleccionado.set(d);
    this.service.detalle(d.codd).subscribe({
      next: (x) => this.detalle.set(x),
      error: (e) => this.error.set(mensajeErrorHttp(e))
    });
  }

  pedirConfirmacion(mensaje: string, ejecutar: () => void): void {
    this.confirmacion.set({ mensaje, ejecutar });
  }
  confirmar(): void {
    const c = this.confirmacion();
    this.confirmacion.set(null);
    c?.ejecutar();
  }
  cancelarConfirmacion(): void {
    this.confirmacion.set(null);
  }

  anular(d: Devolucion): void {
    this.pedirConfirmacion(
      `¿Seguro de anular la devolución ${d.codd}? Los ejemplares volverán a quedar como prestados.`,
      () => {
        this.service.anular(d.codd).subscribe({
          next: () => {
            this.mensaje.set('Devolución anulada: los ejemplares quedaron pendientes por devolver');
            this.cargar();
          },
          error: (e) => this.error.set(mensajeErrorHttp(e))
        });
      }
    );
  }
}
