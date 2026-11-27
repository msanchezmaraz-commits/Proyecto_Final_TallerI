import { Component, OnInit, inject, signal } from '@angular/core';
import { DevolucionService } from './devolucion.service';
import { Prestamo, DetallePrestamo } from '../prestamos/prestamo.model';
import { PrestamoService } from '../prestamos/prestamo.service';
import { ConfirmDialog } from '../../shared/components/confirm-dialog/confirm-dialog';
import { Paginador } from '../../shared/components/paginador/paginador';
import { mensajeErrorHttp } from '../../core/utils/http-error';
import { mostrarFecha } from '../../core/utils/fechas';

/**
 * Pantalla B-13 Gestion Devoluciones (PDF pag. 47): filtros por fecha inicio / fecha fin / estudiante /
 * numero (de prestamo o de inventario), radios Devueltos / Prestados y paginador de 15.
 * Al elegir un prestamo se muestra su detalle con un check por ejemplar para marcar los que se devuelven;
 * el boton [Guardar Devolucion] guarda en MDEVOL, DDEVOL y actualiza DPRESTAMO (con confirmacion B-5).
 */
@Component({
  selector: 'app-devoluciones-crud',
  standalone: true,
  imports: [ConfirmDialog, Paginador],
  templateUrl: './devoluciones-crud.html',
  styleUrl: './devoluciones-crud.css'
})
export class DevolucionesCrud implements OnInit {
  private service = inject(DevolucionService);
  private prestamoService = inject(PrestamoService);

  readonly mostrarFecha = mostrarFecha;

  error = signal<string | null>(null);
  mensaje = signal<string | null>(null);

  items = signal<Prestamo[]>([]);
  cargando = signal(true);
  fechaIni = signal('');
  fechaFin = signal('');
  estudianteFiltro = signal('');
  nro = signal('');
  situacion = signal<'P' | 'D'>('P');       // [4] Prestados (por defecto) / Devueltos
  pagina = signal(0);
  totalPaginas = signal(1);
  totalElementos = signal(0);

  seleccionado = signal<Prestamo | null>(null);
  detalle = signal<DetallePrestamo[]>([]);
  marcados = signal<number[]>([]);          // codinv marcados para devolver
  guardando = signal(false);

  confirmacion = signal<{ mensaje: string; ejecutar: () => void } | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    const filtros = { fechaIni: this.fechaIni(), fechaFin: this.fechaFin(), estudiante: this.estudianteFiltro() };
    this.service.prestamos(filtros, this.nro(), this.situacion(), this.pagina(), 15).subscribe({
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
        if (s && !data.content.some((p) => p.codp === s.codp)) {
          this.limpiarSeleccion();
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

  onCambioSituacion(v: 'P' | 'D'): void {
    this.situacion.set(v);
    this.limpiarSeleccion();
    this.recargar();
  }

  irAPagina(p: number): void {
    if (p < 0 || p >= this.totalPaginas()) return;
    this.pagina.set(p);
    this.cargar();
  }

  private limpiarSeleccion(): void {
    this.seleccionado.set(null);
    this.detalle.set([]);
    this.marcados.set([]);
  }

  // Radio: al elegir un prestamo se refresca el [DETALLE DE PRESTAMO]
  seleccionar(p: Prestamo): void {
    this.seleccionado.set(p);
    this.marcados.set([]);
    this.cargarDetalle(p.codp);
  }

  private cargarDetalle(codp: number): void {
    this.prestamoService.detalle(codp).subscribe({
      next: (d) => this.detalle.set(d),
      error: (e) => this.error.set(mensajeErrorHttp(e))
    });
  }

  // Click en el check: indica que se esta devolviendo el ejemplar
  alternar(d: DetallePrestamo, marcado: boolean): void {
    if (d.estado !== 1) return;
    const actuales = this.marcados().filter((c) => c !== d.codinv);
    this.marcados.set(marcado ? [...actuales, d.codinv] : actuales);
  }

  estaMarcado(d: DetallePrestamo): boolean {
    return d.estado !== 1 || this.marcados().includes(d.codinv);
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

  guardarDevolucion(): void {
    const p = this.seleccionado();
    if (!p) return;
    if (this.marcados().length === 0) {
      this.error.set('Marque al menos un ejemplar que se está devolviendo.');
      return;
    }
    const codinvs = this.marcados();
    this.pedirConfirmacion('¿Guardar la devolución de los ejemplares marcados?', () => {
      this.guardando.set(true);
      this.service.registrar(p.codp, codinvs).subscribe({
        next: (r) => {
          this.guardando.set(false);
          this.mensaje.set(`Devolución ${r.codd} registrada correctamente`);
          this.marcados.set([]);
          this.limpiarSeleccion();
          this.cargar();
        },
        error: (e) => {
          this.guardando.set(false);
          this.error.set(mensajeErrorHttp(e));
        }
      });
    });
  }

  tipoTexto(t: number): string {
    return t === 1 ? 'Domicilio' : 'En sala';
  }
}
