import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { Ejemplar } from './ejemplar.model';

@Injectable({ providedIn: 'root' })
export class EjemplarService {
  private http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/biblioteca/ejemplares`;

  // estado = '1' Activos | '0' Bajas | '' Todos
  listar(codt: number, estado: string, page: number, size = 10): Observable<Page<Ejemplar>> {
    let params = new HttpParams().set('codt', codt).set('page', page).set('size', size);
    if (estado) params = params.set('estado', estado);
    return this.http.get<Page<Ejemplar>>(this.baseUrl, { params });
  }

  crear(codt: number, codinv: number): Observable<Ejemplar> {
    return this.http.post<Ejemplar>(this.baseUrl, { codt, codinv });
  }

  modificar(codinv: number, nuevoCodinv: number): Observable<Ejemplar> {
    return this.http.put<Ejemplar>(`${this.baseUrl}/${codinv}`, { nuevoCodinv });
  }

  anular(codinv: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${codinv}`);
  }

  habilitar(codinv: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${codinv}/habilitar`, {});
  }
}
