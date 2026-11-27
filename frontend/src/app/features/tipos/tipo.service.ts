import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { Tipo, TipoRequest } from './tipo.model';

@Injectable({ providedIn: 'root' })
export class TipoService {
  private readonly baseUrl = `${environment.apiUrl}/biblioteca/tipos`;

  constructor(private http: HttpClient) {}

  // filtro = texto libre (Enter), estado = '1' Activos | '0' Bajas | '' Todos
  listar(filtro: string, estado: string, page: number, size = 10): Observable<Page<Tipo>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filtro) params = params.set('filtro', filtro);
    if (estado) params = params.set('estado', estado);

    return this.http.get<Page<Tipo>>(this.baseUrl, { params }).pipe(
      tap((data) => console.log('Respuesta del backend (GET /api/biblioteca/tipos):', data))
    );
  }

  crear(body: TipoRequest): Observable<Tipo> {
    return this.http.post<Tipo>(this.baseUrl, body);
  }

  actualizar(codtipo: number, body: TipoRequest): Observable<Tipo> {
    return this.http.put<Tipo>(`${this.baseUrl}/${codtipo}`, body);
  }

  anular(codtipo: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${codtipo}`);
  }

  habilitar(codtipo: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${codtipo}/habilitar`, {});
  }
}
