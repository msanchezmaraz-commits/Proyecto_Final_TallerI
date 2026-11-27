import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { MenuAdminService } from '../menu-admin.service';
import { MenuAdmin, MenuRequest } from '../menu.model';
import { ConfirmDialog } from '../../../shared/components/confirm-dialog/confirm-dialog';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { mensajeErrorHttp } from '../../../core/utils/http-error';

/**
 * Pantalla B-16 Gestion Menus (PDF pag. 53): filtro por nombre (Enter), radios Activos/Bajas/Todos, paginador de 10
 * e iconos M (modificar), B (eliminar / baja) y H (habilitar). Los procesos de cada menu se asignan en la pantalla B-17.
 * Toda accion de escritura pasa primero por el dialogo de confirmacion B-5.
 */
@Component({
  selector: 'app-menus-crud',
  standalone: true,
  imports: [ReactiveFormsModule, ConfirmDialog, Paginador],
  templateUrl: './menus-crud.html',
  styleUrl: './menus-crud.css'
})
export class MenusCrud implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(MenuAdminService);

  // ---------- listado ----------
  items = signal<MenuAdmin[]>([]);
  cargando = signal(true);
  error = signal<string | null>(null);
  mensaje = signal<string | null>(null);

  filtro = signal('');
  estadoFiltro = signal<'' | '1' | '0'>('1');       // [2] Activos / Bajas / Todos

  pagina = signal(0);               // 0-based
  totalPaginas = signal(1);
  totalElementos = signal(0);

  // ---------- B-5: ventana de dialogo generica (confirmacion) ----------
  confirmacion = signal<{ mensaje: string; ejecutar: () => void } | null>(null);

  // ---------- formulario Adicionar / Modificar ----------
  formAbierto = signal(false);
  editando = signal<MenuAdmin | null>(null);
  guardando = signal(false);
  formError = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(40)]]
  });

  ngOnInit(): void {
    this.cargar();
  }

  // ================= Listado =================

  cargar(): void {
    this.cargando.set(true);
    this.service.buscar(this.filtro(), this.estadoFiltro(), this.pagina(), 10).subscribe({
      next: (data) => {
        // Si se elimino el ultimo registro de la ultima pagina, retrocede una pagina
        if (data.content.length === 0 && this.pagina() > 0) {
          this.pagina.set(this.pagina() - 1);
          this.cargar();
          return;
        }
        this.items.set(data.content);
        this.totalPaginas.set(Math.max(data.totalPages, 1));
        this.totalElementos.set(data.totalElements);
        this.cargando.set(false);
      },
      error: (e) => {
        this.cargando.set(false);
        this.error.set(mensajeErrorHttp(e));
      }
    });
  }

  // [1] Filtro: se ejecuta al presionar Enter
  onFiltroEnter(): void {
    this.pagina.set(0);
    this.cargar();
  }

  // [2] Activos / Bajas / Todos: se ejecuta al cambiar la opcion
  onCambioEstado(valor: '' | '1' | '0'): void {
    this.estadoFiltro.set(valor);
    this.pagina.set(0);
    this.cargar();
  }

  // [3] Paginador
  irAPagina(p: number): void {
    if (p < 0 || p >= this.totalPaginas()) return;
    this.pagina.set(p);
    this.cargar();
  }

  // ================= B-5: confirmacion generica =================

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
    this.editando.set(null);
    this.formError.set(null);
    this.form.reset({ nombre: '' });
    this.formAbierto.set(true);
  }

  editar(x: MenuAdmin): void {
    this.editando.set(x);
    this.formError.set(null);
    this.form.reset({ nombre: x.nombre });
    this.formAbierto.set(true);
  }

  cerrarForm(): void {
    this.formAbierto.set(false);
  }

  guardar(): void {
    this.formError.set(null);
    if (this.form.invalid || !this.form.getRawValue().nombre.trim()) {
      this.form.markAllAsTouched();
      this.formError.set('Ingrese el nombre del menú');
      return;
    }

    const actual = this.editando();
    const valores = this.form.getRawValue();
    const body: MenuRequest = { nombre: valores.nombre.trim() };

    this.pedirConfirmacion(
      actual ? '¿Modificar los datos del menú?' : '¿Guardar los datos del menú?',
      () => {
        this.guardando.set(true);
        this.formError.set(null);

        const peticion = actual
          ? this.service.actualizar(actual.codm, body)
          : this.service.crear(body);

        peticion.subscribe({
          next: () => {
            this.guardando.set(false);
            this.formAbierto.set(false);
            this.mensaje.set(actual ? 'Menú modificado correctamente' : 'Menú creado correctamente');
            this.cargar();
          },
          error: (e) => {
            this.guardando.set(false);
            this.formError.set(mensajeErrorHttp(e));
          }
        });
      }
    );
  }

  // ================= Eliminar (baja logica) / Habilitar =================

  eliminar(x: MenuAdmin): void {
    this.pedirConfirmacion(`¿Seguro de eliminar el menú "${x.nombre}"?`, () => {
      this.error.set(null);
      this.service.anular(x.codm).subscribe({
        next: () => {
          this.mensaje.set('Menú dado de baja');
          this.cargar();
        },
        error: (e) => this.error.set(mensajeErrorHttp(e))
      });
    });
  }

  habilitar(x: MenuAdmin): void {
    this.pedirConfirmacion(`¿Seguro de habilitar el menú "${x.nombre}"?`, () => {
      this.error.set(null);
      this.service.habilitar(x.codm).subscribe({
        next: () => {
          this.mensaje.set('Menú habilitado');
          this.cargar();
        },
        error: (e) => this.error.set(mensajeErrorHttp(e))
      });
    });
  }
}