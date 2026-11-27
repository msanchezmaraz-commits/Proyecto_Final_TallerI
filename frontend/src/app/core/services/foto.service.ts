import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface FotoRespuesta {
  codper: number;
  foto: string | null;   // nombre del archivo en el backend ("1.webp") o null si se elimino
}

/**
 * Fotos de las personas. El backend las guarda en su carpeta "fotos" con el
 * codigo de la persona como nombre (1.webp, 2.png...). Si una persona no tiene
 * foto, el backend devuelve la foto por defecto.
 */
@Injectable({ providedIn: 'root' })
export class FotoService {
  // Cambia cada vez que se sube o elimina una foto: obliga al navegador a pedir la imagen de nuevo
  private version = signal(Date.now());

  constructor(private http: HttpClient) {}

  /** URL de la foto de una persona (si codper es null/undefined, devuelve la foto por defecto). */
  url(codper: number | null | undefined): string {
    return `${environment.apiUrl}/fotos/${codper ?? 0}?v=${this.version()}`;
  }

  // ---- el usuario conectado cambia / elimina SU foto (B-3.2) ----

  subirMiFoto(archivo: File): Observable<FotoRespuesta> {
    return this.http
      .post<FotoRespuesta>(`${environment.apiUrl}/fotos/mi-foto`, this.armarFormulario(archivo))
      .pipe(tap((r) => this.registrar('Foto modificada', r)));
  }

  eliminarMiFoto(): Observable<FotoRespuesta> {
    return this.http
      .delete<FotoRespuesta>(`${environment.apiUrl}/fotos/mi-foto`)
      .pipe(tap((r) => this.registrar('Foto eliminada', r)));
  }

  // ---- el administrador cambia / elimina la foto de cualquier persona (pantalla B-4) ----

  subirFotoPersona(codper: number, archivo: File): Observable<FotoRespuesta> {
    return this.http
      .post<FotoRespuesta>(`${environment.apiUrl}/admin/fotos/${codper}`, this.armarFormulario(archivo))
      .pipe(tap((r) => this.registrar('Foto modificada', r)));
  }

  eliminarFotoPersona(codper: number): Observable<FotoRespuesta> {
    return this.http
      .delete<FotoRespuesta>(`${environment.apiUrl}/admin/fotos/${codper}`)
      .pipe(tap((r) => this.registrar('Foto eliminada', r)));
  }

  private armarFormulario(archivo: File): FormData {
    const datos = new FormData();
    datos.append('archivo', archivo);   // el backend lo recibe como @RequestParam("archivo")
    return datos;
  }

  private registrar(accion: string, r: FotoRespuesta): void {
    this.version.set(Date.now());
    console.log(
      `${accion} -> código de la foto (codper): ${r.codper} | archivo en el backend: ` +
        `${r.foto ?? '(ninguno: se usa la foto por defecto)'}`
    );
  }
}
