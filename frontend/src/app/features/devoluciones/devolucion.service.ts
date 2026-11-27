import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { Prestamo } from '../prestamos/prestamo.model';
import { DetalleDevolucion, Devolucion, DevolucionFiltros } from './devolucion.model';

@Injectable({ providedIn: 'root' })
export class DevolucionService {
  private http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/biblioteca/devoluciones`;

  private base(f: DevolucionFiltros, page: number, size: number): HttpParams {
    let params = new HttpParams().set('page', page).set('size', size);
    if (f.fechaIni) params = params.set('fechaIni', f.fechaIni);
    if (f.fechaFin) params = params.set('fechaFin', f.fechaFin);
    if (f.estudiante) params = params.set('estudiante', f.estudiante);
    return params;
  }

  // ---- B-13: prestamos (situacion P = Prestados, D = Devueltos); nro = nro. de prestamo o de inventario ----
  prestamos(f: DevolucionFiltros, nro: string, situacion: 'P' | 'D', page: number, size = 15): Observable<Page<Prestamo>> {
    let params = this.base(f, page, size).set('situacion', situacion);
    if (nro) params = params.set('nro', nro);
    return this.http.get<Page<Prestamo>>(`${this.baseUrl}/prestamos`, { params });
  }

  registrar(codp: number, codinvs: number[]): Observable<{ codd: number }> {
    return this.http.post<{ codd: number }>(this.baseUrl, { codp, codinvs });
  }

  // ---- B-14: devoluciones registradas ----
  listar(f: DevolucionFiltros, estado: string, page: number, size = 15): Observable<Page<Devolucion>> {
    let params = this.base(f, page, size);
    if (estado) params = params.set('estado', estado);
    return this.http.get<Page<Devolucion>>(this.baseUrl, { params });
  }

  detalle(codd: number): Observable<DetalleDevolucion[]> {
    return this.http.get<DetalleDevolucion[]>(`${this.baseUrl}/${codd}/detalle`);
  }

  anular(codd: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${codd}`);
  }
}
