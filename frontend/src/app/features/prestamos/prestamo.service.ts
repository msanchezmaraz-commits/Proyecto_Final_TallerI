import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { DetallePrestamo, Estudiante, Libre, Prestamo, PrestamoFiltros, PrestamoRequest } from './prestamo.model';

@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/biblioteca/prestamos`;

  listar(f: PrestamoFiltros, page: number, size = 15): Observable<Page<Prestamo>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (f.fechaIni) params = params.set('fechaIni', f.fechaIni);
    if (f.fechaFin) params = params.set('fechaFin', f.fechaFin);
    if (f.estudiante) params = params.set('estudiante', f.estudiante);
    if (f.estado) params = params.set('estado', f.estado);
    return this.http.get<Page<Prestamo>>(this.baseUrl, { params });
  }

  obtener(codp: number): Observable<Prestamo> {
    return this.http.get<Prestamo>(`${this.baseUrl}/${codp}`);
  }

  detalle(codp: number): Observable<DetallePrestamo[]> {
    return this.http.get<DetallePrestamo[]>(`${this.baseUrl}/${codp}/detalle`);
  }

  crear(body: PrestamoRequest): Observable<Prestamo> {
    return this.http.post<Prestamo>(this.baseUrl, body);
  }

  anular(codp: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${codp}`);
  }

  estudiantes(filtro: string): Observable<Estudiante[]> {
    let params = new HttpParams();
    if (filtro) params = params.set('filtro', filtro);
    return this.http.get<Estudiante[]>(`${this.baseUrl}/estudiantes`, { params });
  }

  libres(): Observable<Libre[]> {
    return this.http.get<Libre[]>(`${this.baseUrl}/libres`);
  }
}
