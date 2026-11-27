import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { Page } from '../../core/models/page.model';
import { environment } from '../../../environments/environment';
import { MenuAdmin, MenuRequest, Proceso } from './menu.model';

@Injectable({ providedIn: 'root' })
export class MenuAdminService {
  private readonly baseUrl = `${environment.apiUrl}/admin`;

  constructor(private http: HttpClient) {}

  listar(): Observable<MenuAdmin[]> {
    return this.http.get<MenuAdmin[]>(`${this.baseUrl}/menus`).pipe(
      tap((data) => console.log('Respuesta del backend (GET /api/admin/menus):', data))
    );
  }

  // PROCESOS es una tabla estatica: solo se consulta
  listarProcesos(): Observable<Proceso[]> {
    return this.http.get<Proceso[]>(`${this.baseUrl}/procesos`).pipe(
      tap((data) => console.log('Respuesta del backend (GET /api/admin/procesos):', data))
    );
  }

  crear(body: MenuRequest): Observable<MenuAdmin> {
    return this.http.post<MenuAdmin>(`${this.baseUrl}/menus`, body);
  }

  actualizar(codm: number, body: MenuRequest): Observable<MenuAdmin> {
    return this.http.put<MenuAdmin>(`${this.baseUrl}/menus/${codm}`, body);
  }

  anular(codm: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/menus/${codm}`);
  }

  // B-16: filtro (Enter), estado ('1' Activos | '0' Bajas | '' Todos) y paginador (10 por pagina)
  buscar(filtro: string, estado: string, page: number, size = 10): Observable<Page<MenuAdmin>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filtro) params = params.set('filtro', filtro);
    if (estado) params = params.set('estado', estado);
    return this.http.get<Page<MenuAdmin>>(`${this.baseUrl}/menus/buscar`, { params });
  }

  habilitar(codm: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/menus/${codm}/habilitar`, {});
  }
}
