import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { Area, AreaRequest } from './area.model';

@Injectable({ providedIn: 'root' })
export class AreaService {
  private readonly baseUrl = `${environment.apiUrl}/biblioteca/areas`;

  constructor(private http: HttpClient) {}

  // filtro = texto libre (Enter), estado = '1' Activos | '0' Bajas | '' Todos
  listar(filtro: string, estado: string, page: number, size = 10): Observable<Page<Area>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filtro) params = params.set('filtro', filtro);
    if (estado) params = params.set('estado', estado);

    return this.http.get<Page<Area>>(this.baseUrl, { params }).pipe(
      tap((data) => console.log('Respuesta del backend (GET /api/biblioteca/areas):', data))
    );
  }

  crear(body: AreaRequest): Observable<Area> {
    return this.http.post<Area>(this.baseUrl, body);
  }

  actualizar(coda: number, body: AreaRequest): Observable<Area> {
    return this.http.put<Area>(`${this.baseUrl}/${coda}`, body);
  }

  anular(coda: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${coda}`);
  }

  habilitar(coda: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${coda}/habilitar`, {});
  }
}
