import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { TextoService } from './texto.service';
import { Combo, Texto, TextoFiltros, TextoRequest } from './texto.model';
import { ConfirmDialog } from '../../shared/components/confirm-dialog/confirm-dialog';
import { Paginador } from '../../shared/components/paginador/paginador';
import { mensajeErrorHttp } from '../../core/utils/http-error';
import { mostrarFecha } from '../../core/utils/fechas';

/**
 * Pantalla B-10 Gestion Textos (PDF pag. 36): filtro por titulo o autor (Enter), listas de editorial,
 * area y tipo, radios Activos/Bajas/Todos, paginador de 15 e iconos M, B, H y V (ver / imprimir).
 * B-10.1 / B-10.2: formulario con autores (+ / x) y documento digital cuando el tipo tiene SW = 1.
 * Toda accion de escritura pasa por el dialogo de confirmacion B-5.
 */
@Component({
  selector: 'app-textos-crud',
  standalone: true,
  imports: [ReactiveFormsModule, ConfirmDialog, Paginador],
  templateUrl: './textos-crud.html',
  styleUrl: './textos-crud.css'
})
export class TextosCrud implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(TextoService);

  readonly mostrarFecha = mostrarFecha;

  // ---------- listado ----------
  items = signal<Texto[]>([]);
  cargando = signal(true);
  error = signal<string | null>(null);
  mensaje = signal<string | null>(null);

  filtro = signal('');
  editorialSel = signal<number | null>(null);   // [2]
  areaSel = signal<number | null>(null);        // [3]
  tipoSel = signal<number | null>(null);        // [4]
  estadoFiltro = signal<'' | '1' | '0'>('1');   // [5]

  pagina = signal(0);
  totalPaginas = signal(1);
  totalElementos = signal(0);

  // ---------- listas desplegables ----------
  areas = signal<Combo[]>([]);
  editoriales = signal<Combo[]>([]);
  tipos = signal<Combo[]>([]);
  autores = signal<Combo[]>([]);

  // ---------- B-5 ----------
  confirmacion = signal<{ mensaje: string; ejecutar: () => void } | null>(null);

  // ---------- formulario ----------
  formAbierto = signal(false);
  editando = signal<Texto | null>(null);
  guardando = signal(false);
  formError = signal<string | null>(null);

  tipoForm = signal<number | null>(null);        // radio de TIPOS
  autoresForm = signal<number[]>([]);            // 0 = fila sin elegir
  archivo = signal<File | null>(null);           // documento digital elegido

  form = this.fb.nonNullable.group({
    titulo: ['', [Validators.required, Validators.maxLength(150)]],
    isbn: ['', [Validators.maxLength(20)]],
    edicion: [''],
    fechapub: [''],
    coda: [0, [Validators.min(1)]],
    code: [0, [Validators.min(1)]],
    resumen: ['', [Validators.maxLength(1000)]]
  });

  // ---------- V: ver / imprimir ----------
  detalle = signal<Texto | null>(null);

  ngOnInit(): void {
    this.service.areas().subscribe((d) => this.areas.set(d));
    this.service.editoriales().subscribe((d) => this.editoriales.set(d));
    this.service.tipos().subscribe((d) => this.tipos.set(d));
    this.service.autores().subscribe((d) => this.autores.set(d));
    this.cargar();
  }

  // ================= Listado =================

  private filtros(): TextoFiltros {
    return {
      filtro: this.filtro(),
      code: this.editorialSel(),
      coda: this.areaSel(),
      codtipo: this.tipoSel(),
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
      },
      error: (e) => {
        this.cargando.set(false);
        this.error.set(mensajeErrorHttp(e));
      }
    });
  }

  onFiltroEnter(): void {
    this.pagina.set(0);
    this.cargar();
  }

  private aNumero(valor: string): number | null {
    return valor ? Number(valor) : null;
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
  onCambioEstado(v: '' | '1' | '0'): void {
    this.estadoFiltro.set(v);
    this.onFiltroEnter();
  }

  irAPagina(p: number): void {
    if (p < 0 || p >= this.totalPaginas()) return;
    this.pagina.set(p);
    this.cargar();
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

  // ================= Formulario =================

  esDigital(): boolean {
    const t = this.tipos().find((x) => x.id === this.tipoForm());
    return t?.sw === 1;
  }

  elegirTipo(t: Combo): void {
    this.tipoForm.set(t.id);
    if (t.sw !== 1) {
      this.archivo.set(null);
    }
  }

  onArchivo(evento: Event): void {
    const input = evento.target as HTMLInputElement;
    this.archivo.set(input.files && input.files.length > 0 ? input.files[0] : null);
  }

  nombreDocumento(): string {
    const nuevo = this.archivo();
    if (nuevo) return nuevo.name;
    const actual = this.editando();
    return actual && actual.codtipo === this.tipoForm() && actual.documento ? actual.documento : '';
  }

  agregarAutor(): void {
    this.autoresForm.set([...this.autoresForm(), 0]);
  }

  cambiarAutor(indice: number, valor: string): void {
    const copia = [...this.autoresForm()];
    copia[indice] = Number(valor);
    this.autoresForm.set(copia);
  }

  quitarAutor(indice: number): void {
    this.autoresForm.set(this.autoresForm().filter((_, i) => i !== indice));
  }

  nuevo(): void {
    this.editando.set(null);
    this.formError.set(null);
    this.form.reset({ titulo: '', isbn: '', edicion: '', fechapub: '', coda: 0, code: 0, resumen: '' });
    this.tipoForm.set(this.tipos().length > 0 ? this.tipos()[0].id : null);
    this.autoresForm.set([0]);
    this.archivo.set(null);
    this.formAbierto.set(true);
  }

  editar(x: Texto): void {
    this.editando.set(x);
    this.formError.set(null);
    this.form.reset({
      titulo: x.titulo,
      isbn: x.isbn ?? '',
      edicion: x.edicion !== null ? String(x.edicion) : '',
      fechapub: x.fechapub ?? '',
      coda: x.coda,
      code: x.code,
      resumen: x.resumen ?? ''
    });
    this.tipoForm.set(x.codtipo);
    this.autoresForm.set(x.autores.length > 0 ? x.autores.map((a) => a.coda) : [0]);
    this.archivo.set(null);
    this.formAbierto.set(true);
  }

  cerrarForm(): void {
    this.formAbierto.set(false);
  }

  guardar(): void {
    this.formError.set(null);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.formError.set('Complete el título, el área y la editorial.');
      return;
    }
    if (this.tipoForm() === null) {
      this.formError.set('Seleccione el tipo del texto.');
      return;
    }
    if (this.esDigital() && !this.nombreDocumento()) {
      this.formError.set('Este tipo requiere subir el documento digital.');
      return;
    }

    const v = this.form.getRawValue();
    const body: TextoRequest = {
      titulo: v.titulo.trim(),
      resumen: v.resumen.trim(),
      isbn: v.isbn.trim(),
      edicion: v.edicion.trim() ? Number(v.edicion) : null,
      fechapub: v.fechapub ? v.fechapub : null,
      coda: Number(v.coda),
      code: Number(v.code),
      codtipo: this.tipoForm() as number,
      idsAutores: this.autoresForm().filter((id) => id > 0)
    };
    const actual = this.editando();
    const archivo = this.esDigital() ? this.archivo() : null;

    this.pedirConfirmacion(
      actual ? '¿Modificar los datos del texto?' : '¿Guardar los datos del texto?',
      () => {
        this.guardando.set(true);
        const peticion = actual
          ? this.service.actualizar(actual.codt, body, archivo)
          : this.service.crear(body, archivo);
        peticion.subscribe({
          next: () => {
            this.guardando.set(false);
            this.formAbierto.set(false);
            this.mensaje.set(actual ? 'Texto modificado correctamente' : 'Texto creado correctamente');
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

  // ================= Eliminar / Habilitar =================

  eliminar(x: Texto): void {
    this.pedirConfirmacion(`¿Seguro de eliminar los datos del texto "${x.titulo}"?`, () => {
      this.service.anular(x.codt).subscribe({
        next: () => {
          this.mensaje.set('Texto dado de baja');
          this.cargar();
        },
        error: (e) => this.error.set(mensajeErrorHttp(e))
      });
    });
  }

  habilitar(x: Texto): void {
    this.pedirConfirmacion(`¿Seguro de habilitar el texto "${x.titulo}"?`, () => {
      this.service.habilitar(x.codt).subscribe({
        next: () => {
          this.mensaje.set('Texto habilitado');
          this.cargar();
        },
        error: (e) => this.error.set(mensajeErrorHttp(e))
      });
    });
  }

  // ================= V: ver / imprimir =================

  ver(x: Texto): void {
    this.detalle.set(x);
  }
  cerrarDetalle(): void {
    this.detalle.set(null);
  }
  imprimir(): void {
    window.print();
  }

  autoresTexto(x: Texto): string {
    return x.autores.length > 0 ? x.autores.map((a) => a.nombre).join(', ') : 'Sin autores';
  }
}
