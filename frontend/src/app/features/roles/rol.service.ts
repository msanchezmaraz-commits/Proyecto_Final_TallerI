import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Page } from '../../core/models/page.model';
import { environment } from '../../../environments/environment';
import { Rol, RolRequest } from './rol.model';

@Injectable({ providedIn: 'root' })
export class RolService {
  private readonly baseUrl = `${environment.apiUrl}/admin/roles`;

  constructor(private http: HttpClient) {}

  listar(): Observable<Rol[]> {
    return this.http.get<Rol[]>(this.baseUrl).pipe(
      tap((data) => console.log('Respuesta del backend (GET /api/admin/roles):', data))
    );
  }

  crear(body: RolRequest): Observable<Rol> {
    return this.http.post<Rol>(this.baseUrl, body);
  }

  actualizar(codr: number, body: RolRequest): Observable<Rol> {
    return this.http.put<Rol>(`${this.baseUrl}/${codr}`, body);
  }

  anular(codr: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${codr}`);
  }

  // B-15: filtro (Enter), estado ('1' Activos | '0' Bajas | '' Todos) y paginador (15 por pagina)
  buscar(filtro: string, estado: string, page: number, size = 15): Observable<Page<Rol>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filtro) params = params.set('filtro', filtro);
    if (estado) params = params.set('estado', estado);
    return this.http.get<Page<Rol>>(`${this.baseUrl}/buscar`, { params });
  }

  habilitar(codr: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${codr}/habilitar`, {});
  }
}
