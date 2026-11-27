import { Component, OnInit, inject, signal } from '@angular/core';
import { TextoService } from '../textos/texto.service';
import { Combo, Texto, TextoFiltros } from '../textos/texto.model';
import { EjemplarService } from './ejemplar.service';
import { Ejemplar } from './ejemplar.model';
import { ConfirmDialog } from '../../shared/components/confirm-dialog/confirm-dialog';
import { Paginador } from '../../shared/components/paginador/paginador';
import { mensajeErrorHttp } from '../../core/utils/http-error';

/**
 * Pantalla B-11 Gestion de Ejemplares (PDF pag. 40). Arriba se elige un texto (radio) con los filtros de
 * editorial, area y tipo; abajo se gestionan los ejemplares de ese texto (Activos / Bajas, paginador de 10).
 * B-11.1 adicionar (Nro. Inventario), B-11.2 modificar (dato anterior + nuevo), B-11.3 eliminar, B-11.4 habilitar.
 */
@Component({
  selector: 'app-ejemplares-crud',
  standalone: true,
  imports: [ConfirmDialog, Paginador],
  templateUrl: './ejemplares-crud.html',
  styleUrl: './ejemplares-crud.css'
})
export class EjemplaresCrud implements OnInit {
  private textoService = inject(TextoService);
  private service = inject(EjemplarService);

  error = signal<string | null>(null);
  mensaje = signal<string | null>(null);

  // ---------- lista de textos (arriba) ----------
  textos = signal<Texto[]>([]);
  cargandoTextos = signal(true);
  filtro = signal('');
  editorialSel = signal<number | null>(null);
  areaSel = signal<number | null>(null);
  tipoSel = signal<number | null>(null);
  estadoTexto = signal<'' | '1' | '0'>('1');
  paginaTexto = signal(0);
  totalPaginasTexto = signal(1);
  totalElementosTexto = signal(0);

  areas = signal<Combo[]>([]);
  editoriales = signal<Combo[]>([]);
  tipos = signal<Combo[]>([]);

  seleccionado = signal<Texto | null>(null);

  // ---------- detalle de ejemplares (abajo) ----------
  ejemplares = signal<Ejemplar[]>([]);
  estadoEj = signal<'1' | '0'>('1');
  paginaEj = signal(0);
  totalPaginasEj = signal(1);
  totalElementosEj = signal(0);

  // ---------- B-5 ----------
  confirmacion = signal<{ mensaje: string; ejecutar: () => void } | null>(null);

  // ---------- formularios (modal) ----------
  modal = signal<'nuevo' | 'modificar' | null>(null);
  invNuevo = signal('');
  invAnterior = signal<number | null>(null);
  guardando = signal(false);
  formError = signal<string | null>(null);

  ngOnInit(): void {
    this.textoService.areas().subscribe((d) => this.areas.set(d));
    this.textoService.editoriales().subscribe((d) => this.editoriales.set(d));
    this.textoService.tipos().subscribe((d) => this.tipos.set(d));
    this.cargarTextos();
  }

  // ================= Lista de textos =================

  private filtros(): TextoFiltros {
    return {
      filtro: this.filtro(),
      code: this.editorialSel(),
      coda: this.areaSel(),
      codtipo: this.tipoSel(),
      estado: this.estadoTexto()
    };
  }

  cargarTextos(): void {
    this.cargandoTextos.set(true);
    this.textoService.listar(this.filtros(), this.paginaTexto(), 10).subscribe({
      next: (data) => {
        if (data.content.length === 0 && this.paginaTexto() > 0) {
          this.paginaTexto.set(this.paginaTexto() - 1);
          this.cargarTextos();
          return;
        }
        this.textos.set(data.content);
        this.totalPaginasTexto.set(Math.max(data.totalPages, 1));
        this.totalElementosTexto.set(data.totalElements);
        this.cargandoTextos.set(false);
      },
      error: (e) => {
        this.cargandoTextos.set(false);
        this.error.set(mensajeErrorHttp(e));
      }
    });
  }

  onFiltroEnter(): void {
    this.paginaTexto.set(0);
    this.cargarTextos();
  }

  private aNumero(v: string): number | null {
    return v ? Number(v) : null;
  }
  onCambioEditorial(v: string): void {
    this.editorialSel.set(this.aNumero(v));
    this.onFiltroEnter();
  }
  onCambioArea(v: string): void {
    this.areaSel.set(this.aNumero(v));
    this.onFiltroEnter();
  }
  onCambioTipo(v: string): void {
    this.tipoSel.set(this.aNumero(v));
    this.onFiltroEnter();
  }
  onCambioEstadoTexto(v: '' | '1' | '0'): void {
    this.estadoTexto.set(v);
    this.onFiltroEnter();
  }
  irAPaginaTexto(p: number): void {
    if (p < 0 || p >= this.totalPaginasTexto()) return;
    this.paginaTexto.set(p);
    this.cargarTextos();
  }

  // Radio: se eligio un texto y se habilita la gestion de sus ejemplares
  seleccionar(t: Texto): void {
    this.seleccionado.set(t);
    this.paginaEj.set(0);
    this.cargarEjemplares();
  }

  // ================= Detalle de ejemplares =================

  cargarEjemplares(): void {
    const t = this.seleccionado();
    if (!t) return;
    this.service.listar(t.codt, this.estadoEj(), this.paginaEj(), 10).subscribe({
      next: (data) => {
        if (data.content.length === 0 && this.paginaEj() > 0) {
          this.paginaEj.set(this.paginaEj() - 1);
          this.cargarEjemplares();
          return;
        }
        this.ejemplares.set(data.content);
        this.totalPaginasEj.set(Math.max(data.totalPages, 1));
        this.totalElementosEj.set(data.totalElements);
      },
      error: (e) => this.error.set(mensajeErrorHttp(e))
    });
  }

  onCambioEstadoEj(v: '1' | '0'): void {
    this.estadoEj.set(v);
    this.paginaEj.set(0);
    this.cargarEjemplares();
  }

  irAPaginaEj(p: number): void {
    if (p < 0 || p >= this.totalPaginasEj()) return;
    this.paginaEj.set(p);
    this.cargarEjemplares();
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

  // ================= Adicionar / Modificar =================

  nuevo(): void {
    if (!this.seleccionado()) return;
    this.invNuevo.set('');
    this.invAnterior.set(null);
    this.formError.set(null);
    this.modal.set('nuevo');
  }

  editar(e: Ejemplar): void {
    this.invNuevo.set('');
    this.invAnterior.set(e.codinv);
    this.formError.set(null);
    this.modal.set('modificar');
  }

  cerrarModal(): void {
    this.modal.set(null);
  }

  guardar(): void {
    this.formError.set(null);
    const numero = Number(this.invNuevo());
    if (!this.invNuevo().trim() || !Number.isInteger(numero) || numero < 1) {
      this.formError.set('Ingrese un número de inventario válido (entero mayor a 0).');
      return;
    }
    const texto = this.seleccionado();
    const anterior = this.invAnterior();
    const modo = this.modal();
    if (!texto || !modo) return;

    this.pedirConfirmacion(
      modo === 'nuevo' ? '¿Guardar los datos del ejemplar?' : '¿Modificar los datos del ejemplar?',
      () => {
        this.guardando.set(true);
        const peticion =
          modo === 'nuevo' ? this.service.crear(texto.codt, numero) : this.service.modificar(anterior as number, numero);
        peticion.subscribe({
          next: () => {
            this.guardando.set(false);
            this.modal.set(null);
            this.mensaje.set(modo === 'nuevo' ? 'Ejemplar registrado correctamente' : 'Ejemplar modificado correctamente');
            this.cargarEjemplares();
          },
          error: (e) => {
            this.guardando.set(false);
            this.formError.set(mensajeErrorHttp(e));   // por ejemplo: nro. de inventario repetido
          }
        });
      }
    );
  }

  // ================= Eliminar / Habilitar =================

  eliminar(e: Ejemplar): void {
    this.pedirConfirmacion(`¿Seguro de eliminar el ejemplar ${e.codinv}?`, () => {
      this.service.anular(e.codinv).subscribe({
        next: () => {
          this.mensaje.set('Ejemplar dado de baja');
          this.cargarEjemplares();
        },
        error: (er) => this.error.set(mensajeErrorHttp(er))
      });
    });
  }

  habilitar(e: Ejemplar): void {
    this.pedirConfirmacion(`¿Seguro de habilitar el ejemplar ${e.codinv}?`, () => {
      this.service.habilitar(e.codinv).subscribe({
        next: () => {
          this.mensaje.set('Ejemplar habilitado');
          this.cargarEjemplares();
        },
        error: (er) => this.error.set(mensajeErrorHttp(er))
      });
    });
  }
}
