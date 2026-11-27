import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { PersonalService } from '../personal.service';
import { FotoService } from '../../../core/services/foto.service';
import { AccesoRequest, PasswordRequest, Persona, PersonaRequest } from '../personal.model';

/**
 * Pantalla B-4 "Gestion Usuarios" del PDF: listado con filtro + paginador (15 por
 * pagina), radios Activos/Bajas/Todos, select Administrativos/Publico/Todos, e
 * iconos por fila: Modificar (B-4.2), Eliminar/baja (B-4.3), Habilitar (B-4.4),
 * Ver detalle, y Acceso -> Asignar (B-4.5) / Modificar password (B-4.6).
 * Toda accion de escritura pasa primero por el dialogo de confirmacion B-5.
 */
@Component({
  selector: 'app-personal-crud',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './personal-crud.html',
  styleUrl: './personal-crud.css'
})
export class PersonalCrud implements OnInit {
  private fb = inject(FormBuilder);
  private service = inject(PersonalService);
  fotoService = inject(FotoService);

  // ---------- listado ----------
  items = signal<Persona[]>([]);
  cargando = signal(true);
  error = signal<string | null>(null);
  mensaje = signal<string | null>(null);

  filtro = signal('');
  estadoFiltro = signal<'' | '1' | '0'>('');       // [6] Activos / Bajas / Todos
  tipoperFiltro = signal<'' | 'A' | 'P'>('');       // [10] Administrativos / Publico / Todos

  pagina = signal(0);               // 0-based
  totalPaginas = signal(1);
  totalElementos = signal(0);

  // ---------- B-5: ventana de dialogo generica (confirmacion) ----------
  confirmacion = signal<{ mensaje: string; ejecutar: () => void } | null>(null);

  // ---------- B-4.1 / B-4.2: formulario crear/editar ----------
  guardando = signal(false);
  formAbierto = signal(false);
  editando = signal<Persona | null>(null);
  formError = signal<string | null>(null);
  telefonos = signal<string[]>(['']);

  // Foto elegida con "Browse" (se sube al backend despues de guardar la persona)
  archivoFoto = signal<File | null>(null);
  fotoVistaPrevia = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    nombre: ['', Validators.required],
    ap: [''],
    am: [''],
    ci: ['', Validators.required],
    genero: ['M', Validators.required],
    tipoper: ['A', Validators.required],
    estado: [1]
  });

  // ---------- B-4.5 / B-4.6: datos de acceso ----------
  accesoAbierto = signal(false);
  accesoModo = signal<'asignar' | 'modificar'>('asignar');
  accesoPersona = signal<Persona | null>(null);
  accesoError = signal<string | null>(null);
  accesoGuardando = signal(false);

  accesoForm = this.fb.nonNullable.group({
    login: ['', Validators.required],
    password: ['', Validators.required],
    repetirPassword: ['', Validators.required]
  });

  // ---------- Ver detalle (icono "V") ----------
  detalle = signal<Persona | null>(null);

  ngOnInit(): void {
    this.cargar();
  }

  // ================= Listado =================

  cargar(): void {
    this.cargando.set(true);
    this.service.listar(this.filtro(), this.estadoFiltro(), this.tipoperFiltro(), this.pagina()).subscribe({
      next: (data) => {
        this.items.set(data.content);
        this.totalPaginas.set(Math.max(data.totalPages, 1));
        this.totalElementos.set(data.totalElements);
        this.cargando.set(false);
      },
      error: (e) => {
        this.cargando.set(false);
        this.error.set(this.mensajeError(e));
      }
    });
  }

  // [2] Filtro: se ejecuta al presionar Enter
  onFiltroEnter(): void {
    this.pagina.set(0);
    this.cargar();
  }

  // [6] Activos / Bajas / Todos
  onCambioEstado(valor: '' | '1' | '0'): void {
    this.estadoFiltro.set(valor);
    this.pagina.set(0);
    this.cargar();
  }

  // [10] Administrativos / Publico / Todos
  onCambioTipo(valor: '' | 'A' | 'P'): void {
    this.tipoperFiltro.set(valor);
    this.pagina.set(0);
    this.cargar();
  }

  irAPagina(p: number): void {
    if (p < 0 || p >= this.totalPaginas()) return;
    this.pagina.set(p);
    this.cargar();
  }

  paginasVisibles(): number[] {
    // Muestra como maximo 5 numeros de pagina alrededor de la actual
    const total = this.totalPaginas();
    const actual = this.pagina();
    const inicio = Math.max(0, Math.min(actual - 2, total - 5));
    const fin = Math.min(total, inicio + 5);
    return Array.from({ length: fin - inicio }, (_, i) => inicio + i);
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

  // ================= B-4.1 / B-4.2: crear / editar =================

  nuevo(): void {
    this.editando.set(null);
    this.formError.set(null);
    this.form.reset({ nombre: '', ap: '', am: '', ci: '', genero: 'M', tipoper: 'A', estado: 1 });
    this.telefonos.set(['']);
    this.limpiarFotoElegida();
    this.formAbierto.set(true);
  }

  editar(p: Persona): void {
    this.editando.set(p);
    this.formError.set(null);
    this.form.reset({
      nombre: p.nombre,
      ap: p.ap ?? '',
      am: p.am ?? '',
      ci: p.ci,
      genero: p.genero,
      tipoper: p.tipoper,
      estado: p.estado
    });
    this.telefonos.set(p.telefonos.length > 0 ? [...p.telefonos] : ['']);
    this.limpiarFotoElegida();
    this.formAbierto.set(true);
  }

  cerrarForm(): void {
    this.formAbierto.set(false);
  }

  agregarTelefono(): void {
    this.telefonos.update((arr) => [...arr, '']);
  }

  quitarTelefono(i: number): void {
    this.telefonos.update((arr) => arr.filter((_, idx) => idx !== i));
  }

  cambiarTelefono(i: number, valor: string): void {
    this.telefonos.update((arr) => arr.map((v, idx) => (idx === i ? valor : v)));
  }

  guardar(): void {
    this.formError.set(null);
  const datos = this.form.getRawValue();
  const hayTelefono = this.telefonos().some((n) => n.trim().length > 0);

  if (!datos.ci.trim()) {
    this.form.controls.ci.markAsTouched();
    this.formError.set('Introduzca una cédula');
    return;
  }
  if (!datos.nombre.trim()) {
    this.form.controls.nombre.markAsTouched();
    this.formError.set('Introduzca el nombre');
    return;
  }
  if (!datos.ap.trim() && !datos.am.trim()) {
    this.formError.set('Ingrese el apellido paterno o materno');
    return;
  }
  if (!hayTelefono) {
    this.formError.set('Introduzca un número de teléfono');
    return;
  }
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const actual = this.editando();
    const body: PersonaRequest = {
      ...this.form.getRawValue(),
      telefonos: this.telefonos()
        .map((n) => n.trim())
        .filter((n) => n.length > 0)
        .map((numero) => ({ numero }))
    };

    this.pedirConfirmacion(
      actual ? '¿Modificar los datos de esta persona?' : '¿Guardar los datos de la nueva persona?',
      () => {
        this.guardando.set(true);
        this.formError.set(null);

        const peticion = actual
          ? this.service.actualizar(actual.codper, body)
          : this.service.crear(body);

        peticion.subscribe({
          next: (persona) => {
            const mensajeOk = actual ? 'Persona modificada correctamente' : 'Persona creada correctamente';
            const foto = this.archivoFoto();

            if (!foto) {
              this.terminarGuardado(mensajeOk);
              return;
            }

            // La foto se guarda en el backend con el codper de la persona (por eso se sube despues de guardarla)
            this.fotoService.subirFotoPersona(persona.codper, foto).subscribe({
              next: () => this.terminarGuardado(mensajeOk),
              error: (e) => {
                this.guardando.set(false);
                this.formAbierto.set(false);
                this.error.set('La persona se guardó, pero la foto no se pudo subir: ' + this.mensajeError(e));
                this.cargar();
              }
            });
          },
          error: (e) => {
            this.guardando.set(false);
            this.formError.set(this.mensajeError(e));
          }
        });
      }
    );
  }

  private terminarGuardado(mensajeOk: string): void {
    this.guardando.set(false);
    this.formAbierto.set(false);
    this.mensaje.set(mensajeOk);
    this.cargar();
  }

  // ================= Foto de la persona (campo Foto + Browse del formulario) =================

  onFotoSeleccionada(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files.length > 0 ? input.files[0] : null;

    this.formError.set(null);
    this.limpiarFotoElegida();

    if (!file) return;

    if (!file.type.startsWith('image/')) {
      this.formError.set('Selecciona un archivo de imagen (jpg, png, webp o gif).');
      input.value = '';
      return;
    }
    if (file.size > 2 * 1024 * 1024) {
      this.formError.set('La imagen es demasiado grande (máximo 2 MB).');
      input.value = '';
      return;
    }

    this.archivoFoto.set(file);
    const lector = new FileReader();
    lector.onload = () => this.fotoVistaPrevia.set(lector.result as string);
    lector.readAsDataURL(file);
  }

  private limpiarFotoElegida(): void {
    this.archivoFoto.set(null);
    this.fotoVistaPrevia.set(null);
  }

  // Boton "Eliminar foto" (solo al modificar): vuelve a verse la foto por defecto
  eliminarFoto(): void {
    const actual = this.editando();
    if (!actual) return;

    this.pedirConfirmacion('¿Seguro de eliminar la foto de esta persona?', () => {
      this.formError.set(null);
      this.fotoService.eliminarFotoPersona(actual.codper).subscribe({
        next: () => {
          this.limpiarFotoElegida();
          this.mensaje.set('Foto eliminada');
        },
        error: (e) => this.formError.set(this.mensajeError(e))
      });
    });
  }

  // ================= B-4.3 / B-4.4: eliminar (baja) / habilitar =================

  eliminar(p: Persona): void {
    this.pedirConfirmacion(`¿Seguro de eliminar los datos de ${p.nombreCompleto}?`, () => {
      this.error.set(null);
      this.service.anular(p.codper).subscribe({
        next: () => {
          this.mensaje.set('Persona dada de baja');
          this.cargar();
        },
        error: (e) => this.error.set(this.mensajeError(e))
      });
    });
  }

  habilitar(p: Persona): void {
    this.pedirConfirmacion(`¿Seguro de habilitar a ${p.nombreCompleto}?`, () => {
      this.error.set(null);
      this.service.habilitar(p.codper).subscribe({
        next: () => {
          this.mensaje.set('Persona habilitada');
          this.cargar();
        },
        error: (e) => this.error.set(this.mensajeError(e))
      });
    });
  }

  // ================= B-4.5 / B-4.6: datos de acceso =================

  abrirAcceso(p: Persona): void {
    this.accesoPersona.set(p);
    this.accesoModo.set(p.tieneAcceso ? 'modificar' : 'asignar');
    this.accesoError.set(null);
    this.accesoForm.reset({
      login: p.loginAsignado ?? '',
      password: '',
      repetirPassword: ''
    });
    this.accesoAbierto.set(true);
  }

  cerrarAcceso(): void {
    this.accesoAbierto.set(false);
  }

  guardarAcceso(): void {
    if (this.accesoForm.invalid) {
      this.accesoForm.markAllAsTouched();
      return;
    }

    const persona = this.accesoPersona();
    if (!persona) return;

    const valores = this.accesoForm.getRawValue();

    if (valores.password !== valores.repetirPassword) {
      this.accesoError.set('Las contraseñas no coinciden');
      return;
    }

    const esAsignar = this.accesoModo() === 'asignar';

    this.pedirConfirmacion(
      esAsignar ? '¿Asignar estos datos de acceso?' : '¿Modificar la contraseña de esta persona?',
      () => {
        this.accesoGuardando.set(true);
        this.accesoError.set(null);

        const peticion = esAsignar
          ? this.service.asignarAcceso(persona.codper, valores as AccesoRequest)
          : this.service.modificarAcceso(persona.codper, {
              password: valores.password,
              repetirPassword: valores.repetirPassword
            } as PasswordRequest);

        peticion.subscribe({
          next: () => {
            this.accesoGuardando.set(false);
            this.accesoAbierto.set(false);
            this.mensaje.set(esAsignar ? 'Datos de acceso asignados' : 'Contraseña modificada');
            this.cargar();
          },
          error: (e) => {
            this.accesoGuardando.set(false);
            this.accesoError.set(this.mensajeError(e));
          }
        });
      }
    );
  }

  // ================= Ver detalle =================

  ver(p: Persona): void {
    this.detalle.set(p);
  }

  cerrarDetalle(): void {
    this.detalle.set(null);
  }

  // ================= utilidades =================

  private mensajeError(e: unknown): string {
    if (e instanceof HttpErrorResponse) {
      if (e.status === 0) return 'No se pudo conectar con el backend.';
      if (e.status === 403) return 'No tienes permiso: se requiere el rol ADMINISTRADOR.';
      const errores = e.error?.errores;
      if (errores) return Object.values(errores).join('. ');
      return e.error?.mensaje ?? 'Ocurrió un error inesperado.';
    }
    return 'Ocurrió un error inesperado.';
  }
}
