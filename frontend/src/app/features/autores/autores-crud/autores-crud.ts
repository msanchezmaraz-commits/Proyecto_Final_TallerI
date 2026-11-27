import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { AutorService } from '../autor.service';
import { Autor, AutorRequest } from '../autor.model';
import { ConfirmDialog } from '../../../shared/components/confirm-dialog/confirm-dialog';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { mensajeErrorHttp } from '../../../core/utils/http-error';

/**
 * Pantalla B-9 Gestion Autores del PDF v4: listado con filtro por nombre + apellidos (Enter),
 * radios Activos/Bajas/Todos, paginador de 15 elementos e iconos por fila: Modificar (M, B-9.2),
 * Eliminar/baja (B, B-9.3), Habilitar (H, B-9.4) y Ver/Imprimir (V).
 * Toda accion de escritura pasa primero por el dialogo de confirmacion B-5.
 */
@Component({
  selector: 'app-autores-crud',
  standalone: true,
  imports: [ReactiveFormsModule, ConfirmDialog, Paginador],
  templateUrl: './autores-crud.html',
  styleUrl: './autores-crud.css'
})
export class AutoresCrud implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(AutorService);

  // ---------- listado ----------
  items = signal<Autor[]>([]);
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

  // ---------- B-9.1 / B-9.2: formulario Nuevo / Modificar autor ----------
  formAbierto = signal(false);
  editando = signal<Autor | null>(null);
  guardando = signal(false);
  formError = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(60)]],
    ap: ['', Validators.maxLength(40)],
    am: ['', Validators.maxLength(40)],
    genero: ['M']
  });

  // ---------- Ver / imprimir datos completos (icono "V") ----------
  detalle = signal<Autor | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  // ================= Listado =================

  cargar(): void {
    this.cargando.set(true);
    this.service.listar(this.filtro(), this.estadoFiltro(), this.pagina()).subscribe({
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

  // [2] Activos / Bajas / Todos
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

  // ================= B-9.1 / B-9.2: crear / editar =================

  nuevo(): void {
    this.editando.set(null);
    this.formError.set(null);
    this.form.reset({ nombre: '', ap: '', am: '', genero: 'M' });
    this.formAbierto.set(true);
  }

  editar(a: Autor): void {
    this.editando.set(a);
    this.formError.set(null);
    this.form.reset({
      nombre: a.nombre,
      ap: a.ap ?? '',
      am: a.am ?? '',
      genero: a.genero ?? ''
    });
    this.formAbierto.set(true);
  }

  cerrarForm(): void {
    this.formAbierto.set(false);
  }

  guardar(): void {
    this.formError.set(null);
  const datos = this.form.getRawValue();

  if (!datos.nombre.trim()) {
    this.form.controls.nombre.markAsTouched();
    this.formError.set('Ingrese el nombre del autor');
    return;
  }
  if (!datos.ap.trim() && !datos.am.trim()) {
    this.formError.set('El autor necesita al menos un apellido (paterno o materno)');
    return;
  }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const actual = this.editando();
    const valores = this.form.getRawValue();
    const body: AutorRequest = {
      nombre: valores.nombre.trim(),
      ap: valores.ap.trim(),
      am: valores.am.trim(),
      genero: valores.genero
    };

    this.pedirConfirmacion(
      actual ? '¿Modificar los datos del autor?' : '¿Guardar los datos del nuevo autor?',
      () => {
        this.guardando.set(true);
        this.formError.set(null);

        const peticion = actual
          ? this.service.actualizar(actual.coda, body)
          : this.service.crear(body);

        peticion.subscribe({
          next: () => {
            this.guardando.set(false);
            this.formAbierto.set(false);
            this.mensaje.set(actual ? 'Autor modificado correctamente' : 'Autor creado correctamente');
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

  // ================= B-9.3 / B-9.4: eliminar (baja) / habilitar =================

  eliminar(a: Autor): void {
    this.pedirConfirmacion(`¿Seguro de eliminar el autor ${a.nombreCompleto}?`, () => {
      this.error.set(null);
      this.service.anular(a.coda).subscribe({
        next: () => {
          this.mensaje.set('Autor dado de baja');
          this.cargar();
        },
        error: (e) => this.error.set(mensajeErrorHttp(e))
      });
    });
  }

  habilitar(a: Autor): void {
    this.pedirConfirmacion(`¿Seguro de habilitar el autor ${a.nombreCompleto}?`, () => {
      this.error.set(null);
      this.service.habilitar(a.coda).subscribe({
        next: () => {
          this.mensaje.set('Autor habilitado');
          this.cargar();
        },
        error: (e) => this.error.set(mensajeErrorHttp(e))
      });
    });
  }

  // ================= Ver / imprimir (icono V) =================

  ver(a: Autor): void {
    this.detalle.set(a);
  }

  cerrarDetalle(): void {
    this.detalle.set(null);
  }

  imprimir(): void {
    window.print();
  }
}
