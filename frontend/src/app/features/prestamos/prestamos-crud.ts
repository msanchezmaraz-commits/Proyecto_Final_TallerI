import { Component, OnInit, inject, signal } from '@angular/core';
import { PrestamoService } from './prestamo.service';
import { DetallePrestamo, Estudiante, Libre, Prestamo, PrestamoFiltros, PrestamoRequest } from './prestamo.model';
import { ConfirmDialog } from '../../shared/components/confirm-dialog/confirm-dialog';
import { Paginador } from '../../shared/components/paginador/paginador';
import { mensajeErrorHttp } from '../../core/utils/http-error';
import { hoyIso, mostrarFecha, sumarDias } from '../../core/utils/fechas';

/**
 * Pantalla B-12 Gestion Prestamos de Ejemplares (PDF pag. 44): filtros por fecha inicio / fecha fin /
 * estudiante, radios Activos/Bajas/Todos, paginador de 15, detalle del prestamo seleccionado
 * (cod. inventario, titulo y estado prestado/devuelto), eliminar (B) y comprobante imprimible (V).
 * B-12.1: nuevo prestamo con calendario, tipo (en sala / domicilio), estudiante y ejemplares LIBRES.
 */
@Component({
  selector: 'app-prestamos-crud',
  standalone: true,
  imports: [ConfirmDialog, Paginador],
  templateUrl: './prestamos-crud.html',
  styleUrl: './prestamos-crud.css'
})
export class PrestamosCrud implements OnInit {
  private service = inject(PrestamoService);

  readonly mostrarFecha = mostrarFecha;

  error = signal<string | null>(null);
  mensaje = signal<string | null>(null);

  // ---------- listado ----------
  items = signal<Prestamo[]>([]);
  cargando = signal(true);
  fechaIni = signal('');
  fechaFin = signal('');
  estudianteFiltro = signal('');
  estadoFiltro = signal<'' | '1' | '0'>('1');
  pagina = signal(0);
  totalPaginas = signal(1);
  totalElementos = signal(0);

  seleccionado = signal<Prestamo | null>(null);
  detalle = signal<DetallePrestamo[]>([]);

  // ---------- B-5 ----------
  confirmacion = signal<{ mensaje: string; ejecutar: () => void } | null>(null);

  // ---------- B-12.1 nuevo prestamo ----------
  formAbierto = signal(false);
  guardando = signal(false);
  formError = signal<string | null>(null);
  fFecha = signal(hoyIso());
  fIni = signal(hoyIso());
  fFin = signal(sumarDias(hoyIso(), 7));
  fTipo = signal<1 | 2>(1);                 // 1 = Domicilio, 2 = En sala
  fCi = signal('');
  filtroEst = signal('');
  estudiantes = signal<Estudiante[]>([]);
  libres = signal<Libre[]>([]);
  filas = signal<number[]>([0]);            // codinv elegido en cada fila (0 = sin elegir)

  // ---------- V: comprobante ----------
  comprobante = signal<Prestamo | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  // ================= Listado =================

  private filtros(): PrestamoFiltros {
    return {
      fechaIni: this.fechaIni(),
      fechaFin: this.fechaFin(),
      estudiante: this.estudianteFiltro(),
      estado: this.estadoFiltro()
    };
  }

  cargar(): void {
    this.cargando.set(true);
    this.service.listar(this.filtros(), this.pagina(), 15).subscribe({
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
        // si el prestamo seleccionado ya no esta en la pagina, se limpia el detalle
        const s = this.seleccionado();
        if (s && !data.content.some((p) => p.codp === s.codp)) {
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

  // Radio: al elegir un prestamo se refresca el [DETALLE DE PRESTAMO]
  seleccionar(p: Prestamo): void {
    this.seleccionado.set(p);
    this.service.detalle(p.codp).subscribe({
      next: (d) => this.detalle.set(d),
      error: (e) => this.error.set(mensajeErrorHttp(e))
    });
  }

  // ================= B-5 =================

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

  // ================= B-12.1 Nuevo prestamo =================

  nuevo(): void {
    this.formError.set(null);
    this.fFecha.set(hoyIso());
    this.fIni.set(hoyIso());
    this.fFin.set(sumarDias(hoyIso(), 7));
    this.fTipo.set(1);
    this.fCi.set('');
    this.filtroEst.set('');
    this.filas.set([0]);
    this.service.estudiantes('').subscribe((d) => this.estudiantes.set(d));
    this.service.libres().subscribe((d) => this.libres.set(d));
    this.formAbierto.set(true);
  }

  cerrarForm(): void {
    this.formAbierto.set(false);
  }

  buscarEstudiantes(): void {
    this.service.estudiantes(this.filtroEst()).subscribe((d) => {
      this.estudiantes.set(d);
      if (!d.some((e) => e.ci === this.fCi())) {
        this.fCi.set('');
      }
    });
  }

  agregarFila(): void {
    this.filas.set([...this.filas(), 0]);
  }

  quitarFila(i: number): void {
    const nuevas = this.filas().filter((_, idx) => idx !== i);
    this.filas.set(nuevas.length > 0 ? nuevas : [0]);
  }

  cambiarFila(i: number, valor: string): void {
    const copia = [...this.filas()];
    copia[i] = Number(valor);
    this.filas.set(copia);
  }

  // Los combos de cada fila solo muestran ejemplares LIBRES que no se eligieron en otra fila
  opcionesFila(i: number): Libre[] {
    const elegidos = this.filas().filter((_, idx) => idx !== i);
    return this.libres().filter((l) => !elegidos.includes(l.codinv));
  }

  guardar(): void {
    this.formError.set(null);
    if (!this.fFecha() || !this.fIni() || !this.fFin()) {
      this.formError.set('Ingrese la fecha, la fecha de inicio y la fecha fin.');
      return;
    }
    if (this.fFin() < this.fIni()) {
      this.formError.set('La fecha fin no puede ser menor a la fecha de inicio.');
      return;
    }
    if (!this.fCi()) {
      this.formError.set('Seleccione al estudiante.');
      return;
    }
    const codinvs = this.filas().filter((c) => c > 0);
    if (codinvs.length === 0) {
      this.formError.set('Agregue al menos un ejemplar al detalle.');
      return;
    }

    const body: PrestamoRequest = {
      fecha: this.fFecha(),
      fini: this.fIni(),
      ffin: this.fFin(),
      tipopres: this.fTipo(),
      ci: this.fCi(),
      codinvs
    };

    this.pedirConfirmacion('¿Guardar los datos del préstamo?', () => {
      this.guardando.set(true);
      this.service.crear(body).subscribe({
        next: (p) => {
          this.guardando.set(false);
          this.formAbierto.set(false);
          this.mensaje.set(`Préstamo ${p.codp} registrado correctamente`);
          this.cargar();
        },
        error: (e) => {
          this.guardando.set(false);
          this.formError.set(mensajeErrorHttp(e));
          this.service.libres().subscribe((d) => this.libres.set(d));   // por si otro usuario presto un ejemplar
        }
      });
    });
  }

  // ================= B-12.2 Eliminar =================

  eliminar(p: Prestamo): void {
    this.pedirConfirmacion(`¿Seguro de eliminar el préstamo ${p.codp}?`, () => {
      this.service.anular(p.codp).subscribe({
        next: () => {
          this.mensaje.set('Préstamo dado de baja');
          this.cargar();
        },
        error: (e) => this.error.set(mensajeErrorHttp(e))
      });
    });
  }

  // ================= V: comprobante =================

  verComprobante(p: Prestamo): void {
    this.service.obtener(p.codp).subscribe({
      next: (c) => this.comprobante.set(c),
      error: (e) => this.error.set(mensajeErrorHttp(e))
    });
  }
  cerrarComprobante(): void {
    this.comprobante.set(null);
  }
  imprimir(): void {
    window.print();
  }

  tipoTexto(t: number): string {
    return t === 1 ? 'Domicilio' : 'En sala';
  }
}
