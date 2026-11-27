import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { Editorial, EditorialRequest } from './editorial.model';

@Injectable({ providedIn: 'root' })
export class EditorialService {
  private readonly baseUrl = `${environment.apiUrl}/biblioteca/editoriales`;

  constructor(private http: HttpClient) {}

  // filtro = texto libre (Enter), estado = '1' Activos | '0' Bajas | '' Todos
  listar(filtro: string, estado: string, page: number, size = 10): Observable<Page<Editorial>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filtro) params = params.set('filtro', filtro);
    if (estado) params = params.set('estado', estado);

    return this.http.get<Page<Editorial>>(this.baseUrl, { params }).pipe(
      tap((data) => console.log('Respuesta del backend (GET /api/biblioteca/editoriales):', data))
    );
  }

  crear(body: EditorialRequest): Observable<Editorial> {
    return this.http.post<Editorial>(this.baseUrl, body);
  }

  actualizar(code: number, body: EditorialRequest): Observable<Editorial> {
    return this.http.put<Editorial>(`${this.baseUrl}/${code}`, body);
  }

  anular(code: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${code}`);
  }

  habilitar(code: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${code}/habilitar`, {});
  }
}
