import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Libro {
  codinv: number;
  titulo: string;
  devuelto: boolean;
}

export interface Prestamo {
  codp: number;
  fecha: string;      // aaaa-mm-dd
  fini: string;
  ffin: string;
  tipo: string;       // Domicilio / En sala
  estado: string;     // Prestado / Devuelto
  libros: Libro[];
}

/** Prestamos de libros del usuario conectado: GET /api/movil/prestamos */
@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private http = inject(HttpClient);

  misPrestamos(): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(`${environment.apiUrl}/movil/prestamos`);
  }
}
