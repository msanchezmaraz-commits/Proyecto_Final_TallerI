import { Component, EventEmitter, Input, Output, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../../core/services/auth.service';
import { FotoService } from '../../../core/services/foto.service';

/**
 * Pantalla B-3.2 "Modificar Fotos" (modo "cambiar") y confirmacion de "Eliminar foto"
 * (modo "eliminar"). Trabaja siempre con la foto del usuario conectado.
 * Origen: boton "Cambiar foto" / "Eliminar foto" del panel B-3.
 */
@Component({
  selector: 'app-foto-modal',
  standalone: true,
  templateUrl: './foto-modal.html',
  styleUrl: './foto-modal.css'
})
export class FotoModal {
  @Input() modo: 'cambiar' | 'eliminar' = 'cambiar';
  @Output() cerrar = new EventEmitter<void>();
  @Output() hecho = new EventEmitter<void>();

  fotoService = inject(FotoService);
  private authService = inject(AuthService);

  archivo = signal<File | null>(null);
  vistaPrevia = signal<string | null>(null);
  guardando = signal(false);
  error = signal<string | null>(null);

  get codper(): number | null {
    return this.authService.currentUser()?.codper ?? null;
  }

  // Boton Browse: el usuario elige la imagen en su computador
  onArchivo(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files.length > 0 ? input.files[0] : null;

    this.error.set(null);
    this.archivo.set(null);
    this.vistaPrevia.set(null);

    if (!file) return;

    if (!file.type.startsWith('image/')) {
      this.error.set('Selecciona un archivo de imagen (jpg, png, webp o gif).');
      input.value = '';
      return;
    }
    if (file.size > 2 * 1024 * 1024) {
      this.error.set('La imagen es demasiado grande (máximo 2 MB).');
      input.value = '';
      return;
    }

    this.archivo.set(file);

    // Vista previa de la imagen elegida, antes de guardarla
    const lector = new FileReader();
    lector.onload = () => this.vistaPrevia.set(lector.result as string);
    lector.readAsDataURL(file);
  }

  // Botones Modificar / Aceptar
  aceptar(): void {
    this.guardando.set(true);
    this.error.set(null);

    const peticion =
      this.modo === 'cambiar'
        ? this.fotoService.subirMiFoto(this.archivo() as File)
        : this.fotoService.eliminarMiFoto();

    peticion.subscribe({
      next: () => {
        this.guardando.set(false);
        this.hecho.emit();
      },
      error: (e) => {
        this.guardando.set(false);
        this.error.set(this.mensajeError(e));
      }
    });
  }

  private mensajeError(e: unknown): string {
    if (e instanceof HttpErrorResponse) {
      if (e.status === 0) return 'No se pudo conectar con el backend.';
      return e.error?.mensaje ?? 'Ocurrió un error inesperado.';
    }
    return 'Ocurrió un error inesperado.';
  }
}
