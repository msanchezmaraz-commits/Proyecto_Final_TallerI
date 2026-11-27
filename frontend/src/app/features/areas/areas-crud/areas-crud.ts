import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { AreaService } from '../area.service';
import { Area, AreaRequest } from '../area.model';
import { ConfirmDialog } from '../../../shared/components/confirm-dialog/confirm-dialog';
import { Paginador } from '../../../shared/components/paginador/paginador';
import { mensajeErrorHttp } from '../../../core/utils/http-error';

/**
 * Pantalla B-6 Gestion Areas del PDF v4: listado con filtro por nombre (Enter), radios
 * Activos/Bajas/Todos, paginador de 10 elementos e iconos por fila: Modificar (M),
 * Eliminar/baja (B) y Habilitar (H). Toda accion de escritura pasa primero por el
 * dialogo de confirmacion B-5.
 */
@Component({
  selector: 'app-area-crud',
  standalone: true,
  imports: [ReactiveFormsModule, ConfirmDialog, Paginador],
  templateUrl: './areas-crud.html',
  styleUrl: './areas-crud.css'
})
export class AreasCrud implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(AreaService);

  // ---------- listado ----------
  items = signal<Area[]>([]);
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
  editando = signal<Area | null>(null);
  guardando = signal(false);
  formError = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.maxLength(40)]],
    nivel: [1, [Validators.required, Validators.min(1)]]
  });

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
    this.form.reset({ nombre: '', nivel: 1 });
    this.formAbierto.set(true);
  }

  editar(x: Area): void {
    this.editando.set(x);
    this.formError.set(null);
    this.form.reset({ nombre: x.nombre, nivel: x.nivel });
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
    this.formError.set('Ingrese el nombre del área');
    return;
  }
  if (!(Number(datos.nivel) >= 1)) {
    this.formError.set('Ingrese un nivel válido (mínimo 1)');
    return;
  }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const actual = this.editando();
    const valores = this.form.getRawValue();
    const body: AreaRequest = {
      nombre: valores.nombre.trim(),
      nivel: Number(valores.nivel)
    };

    this.pedirConfirmacion(
      actual ? '¿Modificar los datos del área?' : '¿Guardar los datos del área?',
      () => {
        this.guardando.set(true);
        this.formError.set(null);

        const peticion = actual
          ? this.service.actualizar(actual.coda, body)
          : this.service.crear(body);

        peticion.subscribe({
          next: (area) => {
            this.guardando.set(false);
            this.formAbierto.set(false);
            this.mensaje.set(
              actual
                ? 'Área modificada correctamente'
                : `Área creada correctamente. Nivel: ${area.nivel}`   // alerta verde con el nivel
            );
            if (!actual) {
              alert(`Área "${area.nombre}" creada con nivel ${area.nivel}`);   // ventana alert() del navegador
            }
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

  eliminar(x: Area): void {
    this.pedirConfirmacion(`¿Seguro de eliminar el área "${x.nombre}"?`, () => {
      this.error.set(null);
      this.service.anular(x.coda).subscribe({
        next: () => {
          this.mensaje.set('Área dada de baja');
          this.cargar();
        },
        error: (e) => this.error.set(mensajeErrorHttp(e))
      });
    });
  }

  habilitar(x: Area): void {
    this.pedirConfirmacion(`¿Seguro de habilitar el área "${x.nombre}"?`, () => {
      this.error.set(null);
      this.service.habilitar(x.coda).subscribe({
        next: () => {
          this.mensaje.set('Área habilitada');
          this.cargar();
        },
        error: (e) => this.error.set(mensajeErrorHttp(e))
      });
    });
  }
}