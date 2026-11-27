import { HttpErrorResponse } from '@angular/common/http';

/**
 * Convierte un error HTTP del backend en un texto para mostrar al usuario.
 * El backend responde { mensaje } (errores de negocio) o { errores: { campo: texto } } (validaciones).
 */
export function mensajeErrorHttp(e: unknown): string {
  if (e instanceof HttpErrorResponse) {
    if (e.status === 0) return 'No se pudo conectar con el backend.';
    if (e.status === 401) return 'Tu sesión expiró. Vuelve a conectarte.';
    if (e.status === 403) return 'No tienes permiso para realizar esta acción.';
    const errores = e.error?.errores;
    if (errores) return Object.values(errores).join('. ');
    return e.error?.mensaje ?? 'Ocurrió un error inesperado.';
  }
  return 'Ocurrió un error inesperado.';
}
