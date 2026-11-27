import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { Autor, AutorRequest } from './autor.model';

@Injectable({ providedIn: 'root' })
export class AutorService {
  private readonly baseUrl = `${environment.apiUrl}/biblioteca/autores`;

  constructor(private http: HttpClient) {}

  // filtro = nombre + apellidos (Enter), estado = '1' Activos | '0' Bajas | '' Todos
  listar(filtro: string, estado: string, page: number, size = 15): Observable<Page<Autor>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filtro) params = params.set('filtro', filtro);
    if (estado) params = params.set('estado', estado);

    return this.http.get<Page<Autor>>(this.baseUrl, { params }).pipe(
      tap((data) => console.log('Respuesta del backend (GET /api/biblioteca/autores):', data))
    );
  }

  crear(body: AutorRequest): Observable<Autor> {
    return this.http.post<Autor>(this.baseUrl, body);
  }

  actualizar(coda: number, body: AutorRequest): Observable<Autor> {
    return this.http.put<Autor>(`${this.baseUrl}/${coda}`, body);
  }

  anular(coda: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${coda}`);
  }

  habilitar(coda: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${coda}/habilitar`, {});
  }
}
